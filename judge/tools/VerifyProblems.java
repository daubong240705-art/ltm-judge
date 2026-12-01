import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

class VerifyProblems {
    static final Path PROBLEMS = Path.of("problems"), REPORTS = Path.of("docs/verify");
    static final Path JAR = Path.of("judge/build/judge.jar").toAbsolutePath();
    static Method parse, write;

    public static void main(String[] args) throws Exception {
        String filter = null;
        int repeat = 2;
        for (int index = 0; index < args.length; index += 2) {
            switch (args[index]) {
                case "--only" -> filter = args[index + 1];
                case "--repeat" -> repeat = Integer.parseInt(args[index + 1]);
                default -> throw new IllegalArgumentException(args[index]);
            }
        }
        if (repeat < 2) throw new IllegalArgumentException("Cần ít nhất 2 lượt để kiểm tra tái lập.");
        run(List.of("judge/tools/Build.java"), Map.of());
        Files.createDirectories(REPORTS);
        var totals = new TreeMap<String, Integer>();
        var bank = new ArrayList<Map<String,Object>>();
        var summary = new StringBuilder("# Kiểm chứng ngân hàng đề\n\n| Đề | Variant | Trạng thái | Lý do / kết quả |\n|---|---|---|---|\n");
        boolean failed = false;
        try (var loader = new URLClassLoader(new URL[]{JAR.toUri().toURL()})) {
            Class<?> json = loader.loadClass("judge.Json");
            parse = json.getDeclaredMethod("parse", String.class);
            write = json.getDeclaredMethod("write", Object.class);
            parse.setAccessible(true);
            write.setAccessible(true);
            for (Object item : (List<?>) read(PROBLEMS.resolve("_inventory.json"))) {
                var metadata = object(item);
                String id = (String) metadata.get("id"), variant = (String) metadata.get("variant");
                Path problem = PROBLEMS.resolve(id), metadataPath = problem.resolve("metadata.json");
                boolean rpc = Set.of("RMI", "WS").contains(metadata.get("protocol")) || variant.startsWith("ws-") || variant.startsWith("rmi-");
                if (!"v1".equals(metadata.get("scope")) && !(rpc && Files.isRegularFile(problem.resolve("flow.json")))) continue;
                if (filter != null && !filter.equals(id) && !filter.equals(variant) && !(filter.equals("rpc") && rpc)) continue;
                Map<String,Object> previous = Files.isRegularFile(metadataPath) ? object(read(metadataPath)) : null;
                if (previous != null) {
                    var sources = new LinkedHashSet<Object>((List<?>) metadata.getOrDefault("sources", List.of()));
                    metadata.putAll(previous);
                    sources.addAll((List<?>) metadata.getOrDefault("sources", List.of()));
                    metadata.put("sources", List.copyOf(sources));
                }
                var details = new StringBuilder();
                String result;
                try {
                    if (!Files.isDirectory(problem.resolve("solutions/reference"))) {
                        var issues = (List<?>) metadata.getOrDefault("issues", List.of());
                        result = "CHƯA CHẠY: Chưa có bộ chấm và lời giải." + (issues.isEmpty() ? "" : " Cần xử lý: " + issues.getFirst());
                        metadata.put("status", "draft");
                    } else {
                        result = verify(problem, repeat, details);
                        savePublicFixtures(loader, problem);
                        boolean publish = "published".equals(metadata.get("status"))
                                || Boolean.TRUE.equals(metadata.get("publishOnVerify"))
                                || !rpc && ((List<?>) metadata.getOrDefault("issues", List.of())).isEmpty();
                        metadata.put("status", publish ? "published" : "verified");
                    }
                } catch (Exception error) {
                    failed = true;
                    result = "Verify không đạt: " + error.getMessage();
                    metadata.put("status", "draft");
                }
                String status = (String) metadata.get("status");
                if (status.equals("draft")) {
                    if (Files.isDirectory(problem.resolve("solutions/reference"))) metadata.put("draftReason", result);
                    else metadata.putIfAbsent("draftReason", result);
                } else metadata.remove("draftReason");
                totals.merge(status, 1, Integer::sum);
                summary.append(row(id, variant, status, result));
                report(metadata, result, details);
                bank.add(metadata);
                if (previous != null && !previous.equals(metadata)) Files.writeString(metadataPath, json(metadata) + "\n");
                System.out.printf("%s: %s — %s%n", id, status, result);
            }
            if (bank.isEmpty()) throw new IllegalArgumentException("Không tìm thấy đề: " + filter);
            if (filter == null) {
                var lines = new ArrayList<String>();
                for (var metadata : bank) lines.add(json(metadata));
                Files.writeString(PROBLEMS.resolve("_bank.json"), "[\n" + String.join(",\n", lines) + "\n]\n");
                Files.writeString(Path.of("docs/VERIFY_REPORT.md"), summary + "\n**Tổng:** " + totals + ".\n");
            }
        }
        System.out.println("Đã xét " + bank.size() + " đề: " + totals);
        if (failed) System.exit(1);
    }

    static void savePublicFixtures(ClassLoader loader, Path problem) throws Exception {
        var find = loader.loadClass("judge.Registry").getDeclaredMethod("find", String.class, String.class);
        find.setAccessible(true);
        var registry = find.invoke(null, problem.getFileName().toString(), "1");
        var accessor = registry.getClass().getDeclaredMethod("spec");
        accessor.setAccessible(true);
        var spec = accessor.invoke(registry);
        var specType = loader.loadClass("judge.ProblemSpec");
        var generate = specType.getMethod("generate", Random.class);
        var expected = specType.getMethod("expected", loader.loadClass("judge.ProblemSpec$TestData"));
        var publicRandom = new Random(1433);
        var fixtures = new ArrayList<String>();
        for (int ordinal = 1; ordinal <= 4; ordinal++) {
            var input = generate.invoke(spec, publicRandom);
            var output = expected.invoke(spec, input);
            var item = new LinkedHashMap<String,Object>();
            item.put("ordinal", ordinal);
            item.put("input", snapshot(input.getClass().getMethod("bindings").invoke(input)));
            item.put("expected", snapshot(output.getClass().getMethod("bindings").invoke(output)));
            fixtures.add("  " + json(item));
        }
        Path path = problem.resolve("tests/public.json");
        Files.createDirectories(path.getParent());
        Files.writeString(path, "[\n" + String.join(",\n", fixtures) + "\n]\n");
    }

    static Object snapshot(Object value) throws ReflectiveOperationException {
        if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean) return value;
        if (value instanceof byte[] bytes) return Base64.getEncoder().encodeToString(bytes);
        if (value instanceof javax.xml.datatype.XMLGregorianCalendar calendar) return calendar.toXMLFormat();
        if (value instanceof int[] integers) return Arrays.stream(integers).boxed().toList();
        if (value instanceof Map<?,?> map) {
            var result = new TreeMap<String,Object>();
            for (var entry : map.entrySet()) result.put((String) entry.getKey(), snapshot(entry.getValue()));
            return result;
        }
        if (value instanceof List<?> list) {
            var result = new ArrayList<>();
            for (Object item : list) result.add(snapshot(item));
            return result;
        }
        var model = new TreeMap<String,Object>();
        for (var field : value.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            model.put(field.getName(), snapshot(field.get(value)));
        }
        return model;
    }

    static String verify(Path problem, int repeat, StringBuilder details) throws Exception {
        Path reference = problem.resolve("solutions/reference");
        List<Path> fixtures = new ArrayList<>(List.of(reference));
        try (var paths = Files.list(problem.resolve("solutions/wrong"))) {
            fixtures.addAll(paths.filter(Files::isDirectory).sorted().toList());
        }
        if (fixtures.size() < 3) throw new IOException("Thiếu lời giải sai.");
        details.append("| Lời giải | Mong đợi | Thực tế | Đạt | Chẩn đoán |\n|---|---|---|---|---|\n");
        Path work = Files.createTempDirectory(JAR.getParent(), "verify-").toRealPath();
        if (!work.startsWith(JAR.getParent().toRealPath())) throw new IOException("Thư mục tạm nằm ngoài build.");
        try {
            Path context = work.resolve("context.json"), seed = work.resolve("seed.json"), result = work.resolve("result.json");
            Files.writeString(context, "{\"studentCode\":\"B00DCCN001\",\"qCode\":\"SelfTest\"}");
            Files.writeString(seed, "{\"publicSeed\":1433,\"nonce\":\"verify-phase-5\"}");
            for (Path fixture : fixtures) {
                String name = fixture.getFileName().toString();
                Object expected = fixture.equals(reference) ? "AC" : object(read(fixture.resolve("expected.json"))).get("verdict");
                if (!fixture.equals(reference) && !Set.of("WA", "TLE", "RE", "CE", "MLE", "Protocol Error", "Format Error").contains(expected)) {
                    throw new IOException(name + ": verdict lời giải sai không hợp lệ.");
                }
                Path submission = Files.createTempDirectory(work, "submission-");
                var sources = new ArrayList<String>();
                copySources(fixture, submission, sources);
                copySources(problem.resolve("model"), submission, sources);
                Files.writeString(submission.resolve("manifest.json"), json(Map.of("sources", sources)));
                List<String> command = List.of("-jar", JAR.toString(), "--submission-dir", submission.toString(),
                        "--context-file", context.toString(), "--problem-id", problem.getFileName().toString(), "--problem-version", "1",
                        "--bind", "127.0.0.1", "--mode", "submit", "--output", result.toString(), "--seed-file", seed.toString());
                List<Object> first = null;
                for (int index = 0; index < repeat; index++) {
                    Files.deleteIfExists(result);
                    run(command, Map.of("HIDDEN_TEST_SEED", "verify-fixture-not-a-production-secret", "SELFTEST_ID", "B00DCCN001;SelfTest", "SELFTEST_HOST", "127.0.0.1"));
                    var actual = object(read(result));
                    if (index == 0) details.append(row(name, expected, actual.get("verdict"), actual.get("passed") + "/" + actual.get("total"), actual.get("diagnosticCode")));
                    if (!Objects.equals(expected, actual.get("verdict"))) throw new IOException(name + ": cần " + expected + ", nhận " + actual.get("verdict") + " / " + actual.get("diagnosticCode"));
                    if (expected.equals("AC") && (!"10".equals(actual.get("passed").toString()) || !"10".equals(actual.get("total").toString()))) throw new IOException(name + ": phải đạt 10/10.");
                    var signature = signature(actual);
                    if (first == null) first = signature;
                    else if (!first.equals(signature)) throw new IOException(name + ": kết quả không tái lập.");
                }
            }
        } finally {
            try (var paths = Files.walk(work)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
        return "Chuẩn 10/10 (4 public, 6 hidden); " + (fixtures.size() - 1) + " lời giải sai đúng verdict; " + repeat + " lượt cùng seed.";
    }

    static List<Object> signature(Map<String,Object> result) {
        var signature = new ArrayList<>(List.of(result.get("verdict"), result.get("diagnosticCode"), result.get("passed"), result.get("total")));
        for (Object test : (List<?>) result.get("tests")) {
            var stable = object(test);
            signature.add(List.of(stable.get("ordinal"), stable.get("visibility"), stable.get("verdict"), stable.get("diagnosticCode")));
        }
        return signature;
    }

    static void report(Map<String,Object> metadata, String result, StringBuilder details) throws IOException {
        var text = new StringBuilder("# ").append(metadata.get("title")).append("\n\n- Trạng thái: `")
                .append(metadata.get("status")).append("`\n- Cổng: ").append(metadata.get("port")).append("\n\n").append(result).append("\n\n").append(details).append('\n');
        for (String key : List.of("assumptions", "issues")) {
            for (Object note : (List<?>) metadata.getOrDefault(key, List.of())) text.append("- ").append(note).append('\n');
        }
        text.append("\nKhông đối chiếu với máy chủ thi thật.\n");
        Files.writeString(REPORTS.resolve(metadata.get("id") + ".md"), text);
    }

    static String row(Object... columns) {
        var row = new StringJoiner(" | ", "| ", " |\n");
        for (Object column : columns) row.add(String.valueOf(column).replace("|", "\\|").replace('\n', ' '));
        return row.toString();
    }

    static void copySources(Path from, Path to, List<String> sources) throws IOException {
        if (!Files.isDirectory(from)) return;
        try (var paths = Files.walk(from)) {
            for (Path path : paths.filter(Files::isRegularFile).filter(file -> file.toString().endsWith(".java")).sorted().toList()) {
                Path relative = from.relativize(path), destination = to.resolve(relative);
                Files.createDirectories(destination.getParent());
                Files.copy(path, destination);
                sources.add(relative.toString().replace(File.separatorChar, '/'));
            }
        }
    }

    static void run(List<String> args, Map<String,String> environment) throws Exception {
        var command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", File.separatorChar == '\\' ? "java.exe" : "java").toString()));
        command.addAll(args);
        var builder = new ProcessBuilder(command).inheritIO();
        builder.environment().putAll(environment);
        var process = builder.start();
        if (!process.waitFor(120, TimeUnit.SECONDS)) {
            process.destroyForcibly().waitFor();
            throw new IOException("Quá thời gian chạy công cụ Java.");
        }
        if (process.exitValue() != 0) throw new IOException("Công cụ Java trả mã " + process.exitValue());
    }

    @SuppressWarnings("unchecked")
    static Map<String,Object> object(Object value) { return (Map<String,Object>) value; }
    static Object read(Path path) throws Exception { return parse.invoke(null, Files.readString(path)); }
    static String json(Object value) throws Exception { return (String) write.invoke(null, value); }
}
