import java.io.*;
import java.nio.file.*;
import java.util.*;

class Build {
    public static void main(String[] args) throws Exception {
        Path root = Path.of("").toRealPath();
        Path build = root.resolve("judge/build");
        Files.createDirectories(build);
        Path staging = Files.createTempDirectory(build, "harness-");
        try {
            Path classes = Files.createDirectory(staging.resolve("classes"));
            Path flows = Files.createDirectory(classes.resolve("flows"));
            var sources = new ArrayList<Path>();
            collect(root.resolve("judge/src"), sources);
            try (var paths = Files.list(root.resolve("problems"))) {
                for (Path problem : paths.filter(path -> Files.isRegularFile(path.resolve("flow.json"))).sorted().toList()) {
                    collect(problem.resolve("spec"), sources);
                    collect(problem.resolve("model"), sources);
                    Files.copy(problem.resolve("flow.json"), flows.resolve(problem.getFileName() + ".json"));
                }
            }
            var compile = new ArrayList<>(List.of("--release", "21", "-encoding", "UTF-8", "-proc:none", "-d", classes.toString()));
            sources.forEach(path -> compile.add(path.toString()));
            run("javac", compile);
            Path jar = staging.resolve("judge.jar");
            run("jar", List.of("--create", "--file", jar.toString(), "--main-class", "judge.Main", "-C", classes.toString(), "."));
            Files.move(jar, build.resolve("judge.jar"), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            System.out.println("Build OK: judge/build/judge.jar");
        } finally {
            try (var paths = Files.walk(staging)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
    private static void collect(Path directory, List<Path> sources) throws IOException {
        if (!Files.isDirectory(directory)) return;
        try (var paths = Files.walk(directory)) {
            sources.addAll(paths.filter(path -> path.toString().endsWith(".java")).sorted().toList());
        }
    }
    private static void run(String tool, List<String> args) throws Exception {
        String suffix = File.separatorChar == '\\' ? ".exe" : "";
        var command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", tool + suffix).toString()));
        command.addAll(args);
        if (new ProcessBuilder(command).inheritIO().start().waitFor() != 0) throw new IOException("Build thất bại: " + tool);
    }
}
