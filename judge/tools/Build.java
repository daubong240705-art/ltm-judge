import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;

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
            var rmiContracts = new HashMap<String, Path>();
            collect(root.resolve("judge/src"), sources);
            try (var paths = Files.list(root.resolve("problems"))) {
                for (Path problem : paths.filter(path -> Files.isRegularFile(path.resolve("flow.json"))).sorted().toList()) {
                    collect(problem.resolve("spec"), sources);
                    var models = new ArrayList<Path>();
                    collect(problem.resolve("model"), models);
                    for (Path model : models) {
                        // Nhiều đề có thể dùng chung một model (vd TCP.Product, RMI.DataService): chỉ biên dịch một lần
                        // khi nội dung giống hệt; khác nội dung là lỗi vì JVM của Exam Server chỉ có một lớp cùng tên.
                        String key = problem.resolve("model").relativize(model).toString().replace('\\', '/');
                        Path previous = rmiContracts.putIfAbsent(key, model);
                        if (previous != null) {
                            if (Files.mismatch(previous, model) != -1) throw new IOException("Model trùng tên nhưng khác nội dung: " + key + " (" + previous + " vs " + model + ")");
                            continue;
                        }
                        sources.add(model);
                    }
                    Files.copy(problem.resolve("flow.json"), flows.resolve(problem.getFileName() + ".json"));
                }
            }
            var compile = new ArrayList<>(List.of("--release", "21", "-encoding", "UTF-8", "-proc:none", "-d", classes.toString()));
            Path libs = root.resolve(System.getenv().getOrDefault("JAXWS_LIB_DIR", "third_party/jaxws-ri/lib"));
            Path ws = Files.createDirectories(build.resolve("ws/lib"));
            List<Path> dependencies;
            try (var paths = Files.list(libs)) {
                dependencies = paths.filter(path -> path.toString().endsWith(".jar")).sorted().toList();
            }
            if (dependencies.isEmpty()) throw new IOException("Thiếu thư viện JAX-WS RI 2.3.7.");
            compile.addAll(List.of("-classpath", libs + File.separator + "*"));
            var manifest = new Manifest();
            var attributes = manifest.getMainAttributes();
            attributes.put(Attributes.Name.MANIFEST_VERSION, "1.0");
            attributes.put(Attributes.Name.MAIN_CLASS, "judge.Main");
            var entries = new ArrayList<>(List.of("ws/client.jar"));
            for (Path dependency : dependencies) {
                Files.copy(dependency, ws.resolve(dependency.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                entries.add("ws/lib/" + dependency.getFileName());
            }
            attributes.put(Attributes.Name.CLASS_PATH, String.join(" ", entries));
            Path manifestFile = staging.resolve("MANIFEST.MF");
            try (var stream = Files.newOutputStream(manifestFile)) { manifest.write(stream); }
            sources.forEach(path -> compile.add(path.toString()));
            run("javac", compile);
            Path jar = staging.resolve("judge.jar");
            Path stub = staging.resolve("client.jar");
            run("jar", List.of("--create", "--file", stub.toString(), "-C", classes.toString(), "vn"));
            try (var paths = Files.walk(classes.resolve("vn"))) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
            run("jar", List.of("--create", "--file", jar.toString(), "--manifest", manifestFile.toString(), "-C", classes.toString(), "."));
            Files.move(stub, ws.resolveSibling("client.jar"), StandardCopyOption.REPLACE_EXISTING);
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
