import com.sun.net.httpserver.*;
import java.io.*;
import java.lang.reflect.Method;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

class ExamServerTest {
    static final String HOST = "127.0.0.1", STUDENT = "B00DCCN001", TOKEN = "local-exam-test-token";
    static final Path JAR = Path.of("judge/build/judge.jar").toAbsolutePath();
    static final BlockingQueue<Map<?,?>> ATTEMPTS = new LinkedBlockingQueue<>();
    static final Map<String,String> VERSIONS = new HashMap<>();
    static final AtomicBoolean RETRY = new AtomicBoolean(true);
    static final Set<String> RECEIVED = ConcurrentHashMap.newKeySet();
    static Method parse, write;
    record Problem(Path path, String slug, String code, String variant, Map<String,Object> row) {}

    public static void main(String[] args) throws Exception {
        check(command(List.of("java", "judge/tools/Build.java"), Map.of(), 120) == 0, "build");
        Path work = Files.createTempDirectory(JAR.getParent(), "exam-test-").toRealPath();
        try (var loader = new URLClassLoader(new URL[]{JAR.toUri().toURL()}); var tasks = Executors.newVirtualThreadPerTaskExecutor()) {
            var json = loader.loadClass("judge.Json");
            parse = json.getDeclaredMethod("parse", String.class);
            write = json.getDeclaredMethod("write", Object.class);
            parse.setAccessible(true);
            write.setAccessible(true);
            var problems = catalog();
            var api = HttpServer.create(new InetSocketAddress(HOST, 0), 16);
            api.setExecutor(tasks);
            api.createContext("/api/internal/", exchange -> respond(exchange, problems));
            api.start();
            Process daemon = null;
            try {
                Path log = work.resolve("daemon.log");
                var builder = new ProcessBuilder("java", "-Dfile.encoding=UTF-8", "-jar", JAR.toString(), "exam-server", "--config", "env")
                        .redirectErrorStream(true).redirectOutput(log.toFile());
                builder.environment().putAll(Map.of("EXAM_PUBLIC_HOST", "localhost", "EXAM_BIND", HOST,
                        "EXAM_SERVER_TOKEN", TOKEN, "WEB_INTERNAL_URL", "http://" + HOST + ":" + api.getAddress().getPort()));
                daemon = builder.start();
                for (int wait = 0; wait < 300 && daemon.isAlive() && !logText(log).contains("TCP ["); wait++) Thread.sleep(100);
                String startup = logText(log);
                check(startup.contains("TCP ["), startup);
                System.out.print(startup);
                var connection = (HttpURLConnection) URI.create("http://" + HOST + ":8080/JNPWS/DataService?wsdl").toURL().openConnection();
                connection.setReadTimeout(5000);
                try (var body = connection.getInputStream()) {
                    String wsdl = new String(body.readAllBytes(), StandardCharsets.UTF_8);
                    check(wsdl.contains("http://localhost:8080/JNPWS/DataService"), "WSDL public host: " + wsdl.substring(0, Math.min(1500, wsdl.length())));
                } finally { connection.disconnect(); }

                var failures = new ArrayList<String>();
                for (var problem : problems) {
                    try { client(work, problem, "reference", "AC"); }
                    catch (Exception error) {
                        String message = problem.slug() + " / reference: " + error;
                        failures.add(message);
                        System.err.println(message);
                    }
                }
                var wrongs = Map.ofEntries(Map.entry("tcp-2206-day-so-collatz", "OmitOne"), Map.entry("tcp-2206-phuong-sai", "SampleVariance"),
                        Map.entry("tcp-1606-loai-bo-nguyen-am", "OnlyVowels"), Map.entry("tcp-2209-sinh-vien", "AlwaysFail"),
                        Map.entry("udp-2207-liet-ke-so-nguyen-to", "SkipTwo"), Map.entry("udp-2209-san-pham", "WrongQuantity"),
                        Map.entry("tcp-char-jnp-600", "wrong-value"), Map.entry("tcp-data-jnp-800", "wrong-value"));
                int wrongCount = 0;
                for (var problem : problems) {
                    String wrong = wrongs.get(problem.slug());
                    if (wrong == null && (problem.variant().startsWith("rmi-") || problem.variant().startsWith("ws-"))) wrong = firstWrongWithWa(problem.slug());
                    if (wrong == null) continue;
                    try { client(work, problem, "wrong/" + wrong, "WA"); wrongCount++; }
                    catch (Exception error) {
                        String message = problem.slug() + " / " + wrong + ": " + error;
                        failures.add(message);
                        System.err.println(message);
                    }
                }
                rejectUnknown();
                rejectModel(loader, problems);
                timeout(problems);
                check(!RETRY.get() && RECEIVED.size() >= 2, "retry chưa chạy");
                check(failures.isEmpty(), String.join("\n", failures) + "\n" + logText(log));
                System.out.printf("ExamServer OK: %d AC, %d WA; WSDL, retry, chung cổng, qCode/MSV sai, lọc object và TLE đạt.%n", problems.size(), wrongCount);
            } finally {
                if (daemon != null && daemon.isAlive()) { daemon.destroyForcibly(); daemon.waitFor(); }
                api.stop(0);
            }
        } finally {
            if (!work.getParent().equals(JAR.getParent().toRealPath())) throw new IOException("Invalid workspace");
            try (var paths = Files.walk(work)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }

    /** Lời giải sai đầu tiên (theo tên) của đề có verdict mong đợi là WA; ưu tiên thư mục "wrong-value". */
    static String firstWrongWithWa(String slug) throws IOException {
        Path root = Path.of("problems", slug, "solutions", "wrong");
        if (Files.isRegularFile(root.resolve("wrong-value/Main.java"))) return "wrong-value";
        if (!Files.isDirectory(root)) return null;
        try (var dirs = Files.list(root)) {
            for (Path dir : dirs.sorted().toList()) {
                Path expected = dir.resolve("expected.json");
                if (Files.isRegularFile(expected) && Files.readString(expected).replaceAll("\\s", "").contains("\"verdict\":\"WA\"")) {
                    return dir.getFileName().toString();
                }
            }
        }
        return null;
    }

    static List<Problem> catalog() throws Exception {
        var result = new ArrayList<Problem>();
        try (var paths = Files.list(Path.of("problems"))) {
            for (Path folder : paths.sorted().toList()) {
                Path metadata = folder.resolve("metadata.json");
                if (!Files.isRegularFile(metadata)) continue;
                Map<?,?> data = (Map<?,?>) parse.invoke(null, Files.readString(metadata));
                if (!"published".equals(data.get("status"))) continue;
                String slug = (String) data.get("id"), variant = (String) data.get("variant"), code = "Test%04d".formatted(result.size());
                String version = UUID.randomUUID().toString();
                VERSIONS.put(code, version);
                result.add(new Problem(folder, slug, code, variant, Map.of("slug", slug, "versionId", version, "port", data.get("port"),
                        "variant", variant, "version", Integer.parseInt(data.get("version").toString()))));
            }
        }
        return result;
    }

    static void respond(HttpExchange exchange, List<Problem> problems) throws IOException {
        try (exchange) {
            if (!TOKEN.equals(exchange.getRequestHeaders().getFirst("x-exam-server-token"))) { exchange.sendResponseHeaders(403, -1); return; }
            try {
                Object body = null;
                switch (exchange.getRequestURI().getPath()) {
                    case "/api/internal/problems" -> body = problems.stream().map(Problem::row).toList();
                    case "/api/internal/resolve" -> {
                        Map<?,?> identity = request(exchange);
                        String version = VERSIONS.get(identity.get("qCode"));
                        if (STUDENT.equals(identity.get("studentCode")) && version != null) body = Map.of("userId", version, "versionId", version);
                    }
                    case "/api/internal/attempts" -> {
                        var row = request(exchange);
                        String id = (String) row.get("id");
                        if (RECEIVED.add(id) && RETRY.compareAndSet(true, false)) { exchange.sendResponseHeaders(503, -1); return; }
                        ATTEMPTS.add(row);
                        body = Map.of("ok", true);
                    }
                    default -> { }
                }
                if (body == null) { exchange.sendResponseHeaders(404, -1); return; }
                byte[] bytes = ((String) write.invoke(null, body)).getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
            } catch (ReflectiveOperationException error) { throw new IOException(error); }
        }
    }

    static Map<?,?> request(HttpExchange exchange) throws IOException, ReflectiveOperationException {
        return (Map<?,?>) parse.invoke(null, new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
    }

    static void client(Path work, Problem problem, String fixture, String expected) throws Exception {
        Path classes = Files.createTempDirectory(work, "client-");
        Path ws = JAR.resolveSibling("ws");
        String deps = classes.toString();
        if (problem.variant().startsWith("ws-")) try (var libs = Files.list(ws.resolve("lib"))) {
            var paths = new ArrayList<>(List.of(ws.resolve("client.jar")));
            paths.addAll(libs.filter(path -> path.toString().endsWith(".jar")).toList());
            deps = String.join(File.pathSeparator, paths.stream().map(Path::toString).toList());
        }
        var sources = new ArrayList<Path>();
        collect(problem.path().resolve("solutions").resolve(fixture), sources);
        collect(problem.path().resolve("model"), sources);
        var compile = new ArrayList<>(List.of("--release", "21", "-encoding", "UTF-8", "-proc:none", "-cp", deps, "-d", classes.toString()));
        String main = null;
        for (Path source : sources) {
            compile.add(source.toString());
            String text = Files.readString(source);
            if (!text.contains("static void main")) continue;
            var match = java.util.regex.Pattern.compile("(?m)^\\s*package\\s+([\\w.]+)\\s*;").matcher(text);
            main = (match.find() ? match.group(1) + "." : "") + source.getFileName().toString().replaceFirst("\\.java$", "");
        }
        check(main != null && javax.tools.ToolProvider.getSystemJavaCompiler().run(null, null, null, compile.toArray(String[]::new)) == 0, "javac / main");
        int exit = command(List.of("java", "-cp", classes + File.pathSeparator + deps, main),
                Map.of("SELFTEST_HOST", HOST, "SELFTEST_ID", STUDENT + ";" + problem.code()), 15);
        var result = ATTEMPTS.poll(6, TimeUnit.SECONDS);
        check(result != null && expected.equals(result.get("verdict")) && problem.code().equals(result.get("qCode")), "mong đợi " + expected + ", nhận " + result);
        check(!"AC".equals(expected) || exit == 0, "client exit " + exit);
        for (String key : List.of("inputText", "expectedText", "submittedText")) check(!result.get(key).toString().isBlank(), key);
        System.out.println(problem.slug() + " / " + fixture + " → " + expected);
    }

    static void rejectUnknown() throws Exception {
        for (String identity : List.of(STUDENT + ";NotFound", "WrongMSV;Test0000")) {
            try (var socket = new Socket(HOST, 2206)) {
                socket.setSoTimeout(2500);
                socket.getOutputStream().write(identity.getBytes(StandardCharsets.UTF_8));
                check(socket.getInputStream().read() == -1, "định danh sai phải đóng kết nối");
            }
        }
        check(ATTEMPTS.poll(400, TimeUnit.MILLISECONDS) == null, "định danh sai không được ghi lượt");
    }

    static void rejectModel(ClassLoader loader, List<Problem> problems) throws Exception {
        var problem = problems.stream().filter(row -> row.slug().equals("tcp-2209-sinh-vien")).findFirst().orElseThrow();
        try (var socket = new Socket(HOST, 2209)) {
            socket.setSoTimeout(2500);
            var output = new ObjectOutputStream(socket.getOutputStream());
            var input = new ObjectInputStream(socket.getInputStream()) {
                @Override protected Class<?> resolveClass(ObjectStreamClass descriptor) throws IOException, ClassNotFoundException {
                    return Class.forName(descriptor.getName(), false, loader);
                }
            };
            output.writeObject(STUDENT + ";" + problem.code());
            output.flush();
            input.readObject();
            output.writeObject(new UnexpectedModel());
            output.flush();
            check(socket.getInputStream().read() == -1, "object ngoài allowlist phải đóng kết nối");
        }
        var result = ATTEMPTS.poll(6, TimeUnit.SECONDS);
        check(result != null && "Protocol Error".equals(result.get("verdict")), "lọc object: " + result);
    }

    private static final class UnexpectedModel implements Serializable {
        private static final long serialVersionUID = 1;
    }

    static void timeout(List<Problem> problems) throws Exception {
        var problem = problems.stream().filter(row -> row.slug().equals("tcp-1604-luy-thua")).findFirst().orElseThrow();
        try (var socket = new Socket(HOST, 1604)) {
            socket.getOutputStream().write((STUDENT + ";" + problem.code()).getBytes(StandardCharsets.UTF_8));
            var result = ATTEMPTS.poll(6, TimeUnit.SECONDS);
            check(result != null && "TLE".equals(result.get("verdict")) && problem.code().equals(result.get("qCode")), "TLE: " + result);
        }
    }

    static void collect(Path directory, List<Path> sources) throws IOException {
        if (!Files.isDirectory(directory)) return;
        try (var paths = Files.walk(directory)) { sources.addAll(paths.filter(path -> path.toString().endsWith(".java")).sorted().toList()); }
    }

    static int command(List<String> command, Map<String,String> environment, int seconds) throws Exception {
        var local = new ArrayList<>(command);
        local.set(0, Path.of(System.getProperty("java.home"), "bin", command.getFirst() + (File.separatorChar == '\\' ? ".exe" : "")).toString());
        var builder = new ProcessBuilder(local).inheritIO();
        builder.environment().putAll(environment);
        var process = builder.start();
        if (!process.waitFor(seconds, TimeUnit.SECONDS)) { process.destroyForcibly().waitFor(); return -1; }
        return process.exitValue();
    }

    static void check(boolean condition, String message) throws IOException { if (!condition) throw new IOException(message); }
    static String logText(Path path) throws IOException { return Files.exists(path) ? new String(Files.readAllBytes(path), StandardCharsets.UTF_8) : ""; }
}
