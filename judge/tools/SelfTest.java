import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

class SelfTest {
    record Fixture(String problem, Path directory, String name, String verdict) {}
    private static final String IDENTITY = "B00DCCN001;SelfTest";
    private static final String HOST = "127.0.0.1";
    private static final Set<String> SAMPLE_IDS = Set.of("tcp-2206-tong-cac-so-nguyen-to", "tcp-2207-phep-toan-co-ban",
            "tcp-2208-hieu-cua-hai-tap-ky-tu", "tcp-2209-san-pham-tinh-giam-gia-theo-gia",
            "udp-2207-tong-cac-chu-so", "udp-2209-san-pham",
            "rmi-rmibyteservice-chuyen-doi-he-bat-phan", "rmi-rmicharacterservice-dem-so-lan-xuat-hien-1",
            "rmi-rmidataservice-phan-tu-lon-thu-k", "rmi-rmiobjectservice-san-pham-1",
            "ws-dataservice-phan-tu-lon-thu-k-va-nho-thu-k", "ws-characterservice-sap-xep-chuoi-theo-so-nguyen-am",
            "ws-objectservice-bai-toan-quan-ly-san-pham");

    public static void main(String[] args) throws Exception {
        run(List.of("judge/tools/Build.java"), Map.of(), false);
        Path build = Path.of("judge/build").toRealPath();
        Path work = Files.createTempDirectory(build, "selftest-");
        boolean passed = true;
        try {
            Path context = work.resolve("context.json");
            Files.writeString(context, "{\"studentCode\":\"B00DCCN001\",\"qCode\":\"SelfTest\"}");
            Path seedFile = work.resolve("fixture-seed.json");
            Files.writeString(seedFile, "{\"publicSeed\":1433,\"nonce\":\"selftest\"}");
            Path results = Files.createDirectory(work.resolve("results"));
            List<Fixture> fixtures = discover();
            if (fixtures.size() < 45 || fixtures.stream().map(Fixture::problem).distinct().count() != SAMPLE_IDS.size())
                throw new IllegalStateException("Thiếu đề hoặc lời giải mẫu.");
            System.out.printf("%-43s %-19s %-16s %-16s %s%n", "Đề", "Lời giải", "Mong đợi", "Thực tế", "Kiểm tra");
            for (Fixture fixture : fixtures) {
                Path submission = Files.createTempDirectory(work, "submission-");
                List<String> sources = new ArrayList<>();
                copySources(fixture.directory(), submission, sources);
                copySources(Path.of("problems", fixture.problem(), "model"), submission, sources);
                Files.writeString(submission.resolve("manifest.json"), "{\"sources\":[\"" + String.join("\",\"", sources) + "\"]}");
                Path output = results.resolve("result.json");
                List<String> command = List.of("-jar", build.resolve("judge.jar").toString(), "--submission-dir", submission.toString(),
                        "--context-file", context.toString(), "--problem-id", fixture.problem(), "--problem-version", "1",
                        "--bind", HOST, "--mode", "submit", "--output", output.toString(), "--seed-file", seedFile.toString());
                String first = execute(command, output), second = execute(command, output);
                String actual = verdict(first);
                boolean same = actual.equals("AC") ? normalize(first).equals(normalize(second))
                        : actual.equals(verdict(second)) && diagnostic(first).equals(diagnostic(second));
                boolean ok = actual.equals(fixture.verdict()) && same && !first.contains(IDENTITY);
                if (actual.equals("AC")) ok &= first.contains("\"passed\":10,\"total\":10") && hiddenCases(first) == 6;
                if (actual.equals("CE")) ok &= first.endsWith("\"tests\":[]}\n");
                System.out.printf("%-43s %-19s %-16s %-16s %s%n", fixture.problem(), fixture.name(), fixture.verdict(), actual, ok ? "PASS" : "FAIL");
                if (!ok) {
                    passed = false;
                    System.err.println("  " + diagnostic(first) + " / " + verdict(second) + ": " + diagnostic(second) + "; tái lập: " + same);
                }
            }
            int correctCases = SAMPLE_IDS.size() * 10;
            System.out.println(passed ? "PASS %d/%d; %d/%d test lời giải đúng mỗi lượt; 2 lượt cùng seed."
                    .formatted(fixtures.size(), fixtures.size(), correctCases, correctCases) : "FAIL: Self-test không đạt.");
        } finally {
            try (var paths = Files.walk(work)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
        if (!passed) System.exit(1);
    }

    private static List<Fixture> discover() throws IOException {
        List<Fixture> fixtures = new ArrayList<>();
        try (var problems = Files.list(Path.of("problems"))) {
            for (Path path : problems.filter(item -> SAMPLE_IDS.contains(item.getFileName().toString())).sorted().toList()) {
                String id = path.getFileName().toString();
                fixtures.add(new Fixture(id, path.resolve("solutions/reference"), "reference", "AC"));
                try (var mutants = Files.list(path.resolve("solutions/wrong"))) {
                    for (Path mutant : mutants.filter(Files::isDirectory).sorted().toList())
                        fixtures.add(new Fixture(id, mutant, mutant.getFileName().toString(), verdict(Files.readString(mutant.resolve("expected.json")))));
                }
            }
        }
        return fixtures;
    }
    private static void copySources(Path from, Path to, List<String> sources) throws IOException {
        if (!Files.isDirectory(from)) return;
        try (var paths = Files.walk(from)) {
            for (Path file : paths.filter(path -> path.toString().endsWith(".java")).sorted().toList()) {
                Path relative = from.relativize(file);
                Path destination = to.resolve(relative);
                Files.createDirectories(destination.getParent());
                Files.copy(file, destination);
                sources.add(relative.toString().replace(File.separatorChar, '/'));
            }
        }
    }
    private static String execute(List<String> command, Path output) throws Exception {
        Files.deleteIfExists(output);
        run(command, Map.of("HIDDEN_TEST_SEED", "self-test-only-not-a-secret", "SELFTEST_ID", IDENTITY, "SELFTEST_HOST", HOST), true);
        return Files.readString(output);
    }
    private static void run(List<String> args, Map<String,String> environment, boolean headless) throws Exception {
        String suffix = File.separatorChar == '\\' ? ".exe" : "";
        var command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java" + suffix).toString()));
        command.addAll(args);
        var builder = new ProcessBuilder(command).inheritIO();
        builder.environment().putAll(environment);
        if (builder.start().waitFor() != 0) throw new IllegalStateException(headless ? "Không đọc được result.json." : "Build thất bại.");
    }
    private static String verdict(String json) { return field(json, "verdict"); }
    private static String diagnostic(String json) { return field(json, "diagnosticCode"); }
    private static String field(String json, String key) {
        var match = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        return match.find() ? match.group(1) : "?";
    }
    private static String normalize(String result) {
        return result.replaceAll("\"elapsedMs\":\\d+", "\"elapsedMs\":0");
    }
    private static int hiddenCases(String result) {
        return (int) Pattern.compile("\\{\"ordinal\":\\d+,\"visibility\":\"hidden\",\"verdict\":\"AC\",\"elapsedMs\":\\d+,\"diagnosticCode\":\"OK\"}")
                .matcher(result).results().count();
    }
}
