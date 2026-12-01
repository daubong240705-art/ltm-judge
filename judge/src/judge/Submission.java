package judge;

import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import static judge.Json.*;
import static judge.Flow.*;

final class Submission {
    record Compilation(String main, Map<String,Object> result) {}
    static String jdk(String tool) {
        String suffix = File.separatorChar == '\\' ? ".exe" : "";
        return Path.of(System.getProperty("java.home"), "bin", tool + suffix).toString();
    }
    static String soapClasspath(Path classes) throws Exception {
        Path root = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI()).resolveSibling("ws");
        Path stub = root.resolve("client.jar");
        if (!Files.isRegularFile(stub)) throw new IOException("Thiếu client SOAP.");
        return classes + File.pathSeparator + stub + File.pathSeparator + root.resolve("lib") + File.separator + "*";
    }
    static Compilation compile(Path directory, Path classes, String classpath, int timeout) throws Exception {
        long start = System.nanoTime();
        var manifest = obj(Json.read(safe(directory, "manifest.json")));
        fields(manifest, "sources mainClass");
        var sources = list(manifest.get("sources"));
        require(!sources.isEmpty() && sources.size() <= 64);
        var command = new ArrayList<>(List.of(jdk("javac"), "--release", "21", "-encoding", "UTF-8", "-proc:none",
                "-classpath", classpath, "-sourcepath", classes.toString(), "-d", classes.toString()));
        Set<String> names = new HashSet<>();
        long size = 0;
        for (Object item : sources) {
            String filename = str(item);
            require(filename.endsWith(".java") && names.add(filename.toLowerCase(Locale.ROOT)));
            Path source = safe(directory, filename);
            size += Files.size(source);
            require(size <= 1048576);
            command.add(source.toString());
        }
        String chosen = manifest.containsKey("mainClass") ? str(manifest.get("mainClass")) : null;
        try (var compiler = new Child(command, directory)) {
            boolean done = compiler.process.waitFor(timeout, TimeUnit.MILLISECONDS);
            String verdict;
            String reason = "";
            if (!done || compiler.process.exitValue() != 0 && compiler.process.exitValue() != 1) verdict = "Judge Error";
            else if (compiler.process.exitValue() == 1) verdict = "CE";
            else {
                List<String> entries = new ArrayList<>();
                try (var files = Files.walk(classes)) {
                    for (Path file : files.filter(path -> path.toString().endsWith(".class")).toList()) {
                        String entry = main(file);
                        if (entry != null && (chosen == null || chosen.equals(entry))) entries.add(entry);
                    }
                }
                verdict = entries.size() == 1 ? "AC" : "CE";
                reason = verdict.equals("AC") ? "" : "Không tìm được main duy nhất; hãy chọn mainClass hợp lệ.";
                chosen = entries.size() == 1 ? entries.getFirst() : null;
            }
            compiler.stop();
            var result = map("verdict", verdict, "elapsedMs", elapsed(start));
            compiler.logs(result, reason);
            for (String channel : List.of("stdout", "stderr")) {
                String log = str(result.get(channel));
                for (Path root : List.of(directory, classes)) log = log.replace(root.toString(), "<workspace>");
                result.put(channel, log);
            }
            return new Compilation(chosen, result);
        }
    }
    static Path safe(Path base, String filename) throws IOException {
        require(!filename.isEmpty() && !filename.contains("\\") && !filename.contains(":") && !filename.startsWith("/"));
        Path path = base;
        for (String part : filename.split("/", -1)) {
            require(!part.isBlank() && !part.equals(".") && !part.equals("..") && !part.endsWith(".") && !part.endsWith(" "));
            path = path.resolve(part);
            require(!Files.isSymbolicLink(path));
        }
        require(Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) && path.toRealPath().startsWith(base));
        return path;
    }
    private static String main(Path file) throws IOException {
        try (var data = new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            if (data.readInt() != 0xcafebabe) throw new IOException();
            data.skipNBytes(4);
            Object[] pool = new Object[data.readUnsignedShort()];
            for (int index = 1; index < pool.length; index++) {
                switch (data.readUnsignedByte()) {
                    case 1 -> pool[index] = data.readUTF();
                    case 7 -> pool[index] = data.readUnsignedShort();
                    case 8, 16, 19, 20 -> data.skipNBytes(2);
                    case 9, 10, 11, 12, 17, 18, 3, 4 -> data.skipNBytes(4);
                    case 5, 6 -> { data.skipNBytes(8); index++; }
                    case 15 -> data.skipNBytes(3);
                    default -> throw new IOException();
                }
            }
            data.readUnsignedShort();
            String name = str(pool[(int) pool[data.readUnsignedShort()]]).replace('/', '.');
            data.readUnsignedShort();
            data.skipNBytes(data.readUnsignedShort() * 2L);
            members(data, pool, false);
            return members(data, pool, true) ? name : null;
        }
    }
    private static boolean members(DataInputStream data, Object[] pool, boolean methods) throws IOException {
        boolean found = false;
        int count = data.readUnsignedShort();
        for (int index = 0; index < count; index++) {
            int flags = data.readUnsignedShort();
            Object name = pool[data.readUnsignedShort()], signature = pool[data.readUnsignedShort()];
            found |= methods && (flags & 9) == 9 && "main".equals(name) && "([Ljava/lang/String;)V".equals(signature);
            int attributes = data.readUnsignedShort();
            for (int attr = 0; attr < attributes; attr++) {
                data.readUnsignedShort(); data.skipNBytes(Integer.toUnsignedLong(data.readInt()));
            }
        }
        return found;
    }
    static long elapsed(long from) { return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - from); }

    static final class Child implements AutoCloseable {
        final Process process;
        final Capture stdout, stderr;
        final Thread outThread, errThread, tracker;
        final Set<ProcessHandle> descendants = ConcurrentHashMap.newKeySet();
        volatile long exitAt = Long.MAX_VALUE;
        boolean stopped;

        Child(List<String> command, Path directory) throws IOException {
            ProcessBuilder builder = new ProcessBuilder(command).directory(directory.toFile());
            builder.environment().keySet().removeIf(key -> Set.of("HIDDEN_TEST_SEED", "JAVA_TOOL_OPTIONS", "JDK_JAVA_OPTIONS",
                    "_JAVA_OPTIONS", "JDK_JAVAC_OPTIONS", "CLASSPATH").contains(key.toUpperCase(Locale.ROOT)));
            process = builder.start();
            process.onExit().thenRun(() -> exitAt = System.nanoTime());
            process.getOutputStream().close();
            stdout = new Capture(process.getInputStream()); stderr = new Capture(process.getErrorStream());
            outThread = Thread.ofVirtual().start(stdout); errThread = Thread.ofVirtual().start(stderr);
            tracker = Thread.ofVirtual().start(() -> {
                while (process.isAlive() && !Thread.currentThread().isInterrupted()) {
                    process.descendants().forEach(descendants::add);
                    try { Thread.sleep(20); } catch (InterruptedException ignored) { break; }
                }
            });
        }
        synchronized void stop() throws InterruptedException {
            if (stopped) return;
            process.descendants().forEach(descendants::add);
            descendants.forEach(ProcessHandle::destroyForcibly);
            if (process.isAlive()) process.destroyForcibly();
            if (!process.waitFor(2, TimeUnit.SECONDS)) throw new IllegalStateException();
            tracker.interrupt(); tracker.join();
            descendants.forEach(ProcessHandle::destroyForcibly);
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (descendants.stream().anyMatch(ProcessHandle::isAlive) && System.nanoTime() < deadline) Thread.sleep(10);
            if (descendants.stream().anyMatch(ProcessHandle::isAlive)) throw new IllegalStateException();
            outThread.join(500); errThread.join(500);
            stopped = true;
        }
        void logs(Map<String,Object> result, String reason) {
            stdout.copyTo(result, "stdout", ""); stderr.copyTo(result, "stderr", reason);
        }
        @Override public void close() throws InterruptedException { stop(); }
    }
    static final class Capture implements Runnable {
        final InputStream source;
        final ByteArrayOutputStream retained = new ByteArrayOutputStream();
        boolean truncated;
        Capture(InputStream source) { this.source = source; }
        @Override public void run() {
            byte[] chunk = new byte[4096];
            try (source) {
                for (int count; (count = source.read(chunk)) != -1;) {
                    synchronized (this) {
                        int keep = Math.min(count, 4096 - retained.size());
                        retained.write(chunk, 0, keep);
                        truncated |= keep < count;
                    }
                }
            } catch (IOException ignored) {}
        }
        synchronized void copyTo(Map<String,Object> result, String key, String suffix) {
            byte[] log = Wire.join(retained.toByteArray(), suffix.isEmpty() ? new byte[0] : Wire.bytes("\n" + suffix));
            result.put(key, new String(log, 0, Math.min(4096, log.length), StandardCharsets.UTF_8));
            result.put(key + "Truncated", truncated || log.length > 4096);
        }
    }
}
