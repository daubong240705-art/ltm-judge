package judge;

import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import static judge.Flow.*;
import static judge.Json.*;
import static judge.Submission.elapsed;

public final class Main {
    static final long PUBLIC_SEED = 1433;
    static final int PUBLIC_COUNT = 4, HIDDEN_COUNT = 6;

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("exam-server")) {
            ExamServer.main(args);
            return;
        }
        Map<String,String> options = new HashMap<>();
        try {
            for (int index = 0; index < args.length; index += 2) {
                require(Set.of("--submission-dir", "--problem-id", "--problem-version", "--mode", "--seed-file",
                        "--context-file", "--bind", "--output", "--sandbox-launch").contains(args[index]));
                require(options.put(args[index], args[index + 1]) == null);
            }
            Path output = Path.of(options.get("--output")).toAbsolutePath().normalize();
            require(output.getFileName().toString().equals("result.json"));
            writeResult(output, evaluate(options));
        } catch (Exception error) {
            System.err.println("Không thể ghi kết quả chấm hoặc tham số CLI không hợp lệ.");
            System.exit(2);
        }
    }

    private static Map<String,Object> evaluate(Map<String,String> options) {
        long start = System.nanoTime();
        String id = options.get("--problem-id"), version = options.get("--problem-version"), mode = options.get("--mode");
        Map<String,Object> compile = map("verdict", "Judge Error", "elapsedMs", 0, "stdout", "", "stderr", "",
                "stdoutTruncated", false, "stderrTruncated", false);
        List<Map<String,Object>> tests = new ArrayList<>();
        int passed = 0, total = 0;
        String verdict = "Judge Error", diagnostic = "CONFIG";
        try {
            require(Set.of("run", "submit").contains(mode));
            Registry registry = Registry.find(id, version);
            Flow flow;
            try (InputStream stream = Main.class.getResourceAsStream("/flows/" + id + ".json")) {
                byte[] bytes = Objects.requireNonNull(stream).readNBytes(262145);
                require(bytes.length <= 262144);
                flow = Flow.load(Json.parse(Wire.text(bytes)), registry);
            }
            var context = obj(Json.read(Path.of(options.get("--context-file"))));
            fields(context, "studentCode qCode compileTimeoutMs acceptTimeoutMs sessionTimeoutMs heapMb");
            String student = str(context.get("studentCode")), code = str(context.get("qCode"));
            require(student.matches("[A-Za-z0-9]{1,64}") && code.matches("[A-Za-z0-9]{1,64}"));
            Session.Limits limits = new Session.Limits(setting(context, "compileTimeoutMs", 10000, 60000),
                    setting(context, "acceptTimeoutMs", 2500, 60000),
                    setting(context, "sessionTimeoutMs", registry.variant().startsWith("ws-") ? 8000 : 5000, 60000),
                    setting(context, "heapMb", 64, 512));
            String bindValue = options.getOrDefault("--bind", "127.0.0.1");
            require(bindValue.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}"));
            InetAddress bind = InetAddress.getByName(bindValue);
            boolean sandbox = "true".equals(options.get("--sandbox-launch"));
            boolean rpc = RpcSession.applies(registry);
            boolean soap = registry.variant().startsWith("ws-");
            if (rpc && sandbox && bind.isAnyLocalAddress()) {
                bind = InetAddress.getByName(RpcSession.EXAM_IP);
            }
            require((sandbox || !bind.isAnyLocalAddress()) && !bind.isMulticastAddress());

            boolean submit = mode.equals("submit");
            Random publicRandom = new Random(PUBLIC_SEED);
            byte[] nonce = new byte[0];
            if (options.containsKey("--seed-file")) {
                var fixture = obj(Json.read(Path.of(options.get("--seed-file"))));
                fields(fixture, "publicSeed nonce");
                require(integer(fixture.get("publicSeed")) == PUBLIC_SEED);
                if (submit && fixture.containsKey("nonce")) nonce = Wire.bytes(str(fixture.get("nonce")));
            }
            Random hiddenRandom = submit ? new Random(hiddenSeed(registry, nonce)) : null;
            List<Session.Plan> plans = new ArrayList<>();
            List<RpcSession.Plan> rpcPlans = new ArrayList<>();
            total = PUBLIC_COUNT + (submit ? HIDDEN_COUNT : 0);
            for (int index = 0; index < total; index++) {
                boolean hidden = index >= PUBLIC_COUNT;
                var data = registry.spec().generate(hidden ? hiddenRandom : publicRandom);
                var expected = registry.spec().expected(data);
                var bindings = new HashMap<>(data.bindings());
                String identity = student + ";" + code;
                bindings.put("identityBytes", Wire.bytes(identity).length);
                if (rpc) rpcPlans.add(RpcSession.plan(flow, bindings, expected.bindings(), student, code, hidden));
                else plans.add(Session.plan(registry, flow, bindings, expected.bindings(), identity, hidden));
            }
            Path directory = Path.of(options.get("--submission-dir")).toRealPath();
            Path outputDir = Path.of(options.get("--output")).toAbsolutePath().normalize().getParent().toRealPath();
            require(!outputDir.startsWith(directory));
            Path classes = sandbox ? Files.createTempDirectory("classes-") : Files.createTempDirectory(outputDir, "classes-");
            try {
                if (sandbox) Files.setPosixFilePermissions(classes, java.nio.file.attribute.PosixFilePermissions.fromString("rwxr-xr-x"));
                diagnostic = "COMPILE";
                String classpath = soap ? Submission.soapClasspath(classes) : classes.toString();
                var compiled = Submission.compile(directory, classes, classpath, limits.compileMs());
                compile = compiled.result();
                verdict = str(compile.get("verdict"));
                if (verdict.equals("AC")) {
                    diagnostic = "OK";
                    for (int index = 0; index < total; index++) {
                        Map<String,Object> test = rpc
                                ? RpcSession.run(registry, flow, rpcPlans.get(index), limits, bind, classes, directory, compiled.main(), index + 1, sandbox)
                                : Session.run(registry, flow, plans.get(index), limits, bind, classes, directory, compiled.main(), index + 1, sandbox);
                        tests.add(test);
                        verdict = str(test.get("verdict"));
                        if (!verdict.equals("AC")) { diagnostic = str(test.get("diagnosticCode")); break; }
                        passed++;
                    }
                }
            } finally { deleteTree(classes); }
        } catch (Exception error) {
            if (verdict.equals("AC")) diagnostic = error instanceof BindException ? "BIND" : "RUNNER";
            verdict = "Judge Error";
        }
        long duration = elapsed(start);
        return map("schemaVersion", 1, "problemId", id, "problemVersion", version, "mode", mode, "verdict", verdict,
                "elapsedMs", "submit".equals(mode) ? (duration + 50) / 100 * 100 : duration, "passed", passed, "total", total,
                "diagnosticCode", diagnostic, "compile", compile, "tests", tests);
    }

    static void deleteTree(Path directory) throws IOException {
        try (var paths = Files.walk(directory)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
        }
    }
    private static int setting(Map<String,Object> values, String key, int fallback, int max) {
        return limit(values.getOrDefault(key, fallback), 1, max);
    }
    private static long hiddenSeed(Registry registry, byte[] nonce) throws NoSuchAlgorithmException {
        String value = System.getenv("HIDDEN_TEST_SEED");
        require(value != null && !value.isBlank());
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        for (byte[] part : List.of(Wire.bytes(value), Wire.bytes(registry.id()), Wire.bytes("1"), nonce)) {
            digest.update(ByteBuffer.allocate(4).putInt(part.length).array());
            digest.update(part);
        }
        return ByteBuffer.wrap(digest.digest()).getLong();
    }
    private static void writeResult(Path output, Map<String,Object> result) throws IOException {
        Path temporary = Files.createTempFile(output.getParent(), "result-", ".tmp");
        try {
            byte[] bytes = Wire.bytes(Json.write(result) + "\n");
            if (bytes.length > 2 * 1024 * 1024) {
                for (Object item : list(result.get("tests"))) {
                    var test = obj(item);
                    if (test.containsKey("events")) { test.put("events", List.of()); test.put("eventsTruncated", true); }
                }
                bytes = Wire.bytes(Json.write(result) + "\n");
            }
            Files.write(temporary, bytes);
            Files.move(temporary, output, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temporary); }
    }
}
