package judge;

import java.io.*;
import java.net.*;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static judge.Json.*;
import static judge.Flow.require;

final class ExamServer implements AutoCloseable {
    record Problem(Registry registry, Flow flow) {}
    record Identity(String student, String code) {
        static Identity parse(String value) throws Wire.Protocol {
            String[] parts = value.split(";", -1);
            if (parts.length != 2 || !valid(parts[0], parts[1])) throw new Wire.Protocol();
            return new Identity(parts[0], parts[1]);
        }
        static boolean valid(String student, String code) {
            return student != null && code != null && student.matches("[A-Za-z0-9]{1,64}") && code.matches("[A-Za-z0-9]{8}");
        }
        String wire() { return student + ";" + code; }
    }
    record Target(String user, String version, Problem problem) {}
    record Config(InetAddress bind, String host, URI url, String token) {
        static Config load(String source) throws IOException {
            var values = source.equals("env") ? Map.<String,Object>of() : obj(read(Path.of(source)));
            String bind = value(values, "EXAM_BIND", "0.0.0.0");
            String host = value(values, "EXAM_PUBLIC_HOST", "127.0.0.1");
            String token = value(values, "EXAM_SERVER_TOKEN", "");
            URI url = URI.create(value(values, "WEB_INTERNAL_URL", "http://web:3000"));
            require(host.matches("[A-Za-z0-9.-]{1,253}") && token.matches("[!-~]{16,256}") && url.getHost() != null
                    && (url.getScheme().equals("http") || url.getScheme().equals("https")) && url.getUserInfo() == null
                    && url.getQuery() == null && url.getFragment() == null && Set.of("", "/").contains(url.getPath()));
            return new Config(InetAddress.getByName(bind), host, url, token);
        }
        private static String value(Map<String,Object> values, String key, String fallback) {
            return str(values.getOrDefault(key, System.getenv().getOrDefault(key, fallback)));
        }
    }

    static final int TCP_LIMIT = 96, UDP_LIMIT = 32, RPC_LIMIT = 64, IP_LIMIT = 8;
    static final long SESSION_NANOS = TimeUnit.SECONDS.toNanos(5);
    final Config config;
    final ExamApi api;
    final SecureRandom random = new SecureRandom();
    final ScheduledThreadPoolExecutor timer = new ScheduledThreadPoolExecutor(1, Thread.ofPlatform().daemon().factory());
    private final ExecutorService workers = Executors.newVirtualThreadPerTaskExecutor();
    private final List<AutoCloseable> listeners = new ArrayList<>();
    private final Set<Socket> peers = ConcurrentHashMap.newKeySet();
    final Map<String,Problem> catalog = new HashMap<>();
    private final Map<String,Integer> activeByIp = new HashMap<>();
    private final Map<String,Quota> quotas = new LinkedHashMap<>();
    private int active;
    private volatile boolean closed;
    private record Quota(long from, int count) {}

    ExamServer(Config config) {
        this.config = config;
        this.api = new ExamApi(config);
        timer.setRemoveOnCancelPolicy(true);
    }

    static void main(String[] args) {
        try {
            require(args.length == 3 && args[1].equals("--config"));
            try (var server = new ExamServer(Config.load(args[2]))) {
                Runtime.getRuntime().addShutdownHook(new Thread(server::close));
                server.start();
                new CountDownLatch(1).await();
            }
        } catch (Exception error) {
            System.err.println("Không thể khởi động máy chủ luyện thi: " + error.getClass().getSimpleName());
            System.exit(2);
        }
    }

    void start() throws Exception {
        Map<Integer,Set<String>> tcp = new TreeMap<>();
        Set<Integer> udp = new TreeSet<>();
        Map<Integer,List<Problem>> rmi = new TreeMap<>(), soap = new TreeMap<>();
        for (Object item : list(api.catalog())) {
            var row = obj(item);
            var registry = Registry.find(str(row.get("slug")), Integer.toString(integer(row.get("version"))));
            require(registry.port() == integer(row.get("port")) && registry.variant().equals(str(row.get("variant"))));
            Flow flow;
            try (InputStream stream = Objects.requireNonNull(Main.class.getResourceAsStream("/flows/" + registry.id() + ".json"))) {
                flow = Flow.load(parse(Wire.text(stream.readNBytes(Flow.FRAME + 1))), registry);
            }
            var problem = new Problem(registry, flow);
            require(catalog.put(str(row.get("versionId")), problem) == null);
            if (registry.variant().startsWith("tcp-")) {
                tcp.computeIfAbsent(registry.port(), key -> new TreeSet<>()).add(flow.steps().getFirst().type());
            } else if (registry.variant().startsWith("udp-")) udp.add(registry.port());
            else if (registry.variant().startsWith("rmi-")) rmi.computeIfAbsent(registry.port(), key -> new ArrayList<>()).add(problem);
            else soap.computeIfAbsent(registry.port(), key -> new ArrayList<>()).add(problem);
        }
        ExamRpc.configure(config.host(), catalog.values());
        var rpc = new ExamRpc(this);
        for (var entry : rmi.entrySet()) listeners.add(rpc.openRmi(entry.getKey(), entry.getValue()));
        for (var entry : soap.entrySet()) listeners.add(rpc.openSoap(entry.getKey(), entry.getValue()));
        for (var entry : tcp.entrySet()) {
            var listener = new ServerSocket();
            listeners.add(listener);
            listener.setReuseAddress(true);
            listener.bind(new InetSocketAddress(config.bind(), entry.getKey()), TCP_LIMIT);
            workers.submit(() -> accept(listener, entry.getKey(), entry.getValue()));
        }
        for (int port : udp) {
            var listener = new DatagramSocket(new InetSocketAddress(config.bind(), port));
            listeners.add(listener);
            workers.submit(() -> datagrams(listener, port));
        }
        var tcpPorts = new TreeSet<>(tcp.keySet());
        tcpPorts.addAll(rmi.keySet());
        for (int port : rmi.keySet()) tcpPorts.add(RmiServer.exportPort(port));
        tcpPorts.addAll(soap.keySet());
        System.out.printf("Máy chủ luyện thi sẵn sàng: %d đề; TCP %s; UDP %s%n", catalog.size(), tcpPorts, udp);
    }

    synchronized boolean acquire(String ip) {
        if (closed || active >= TCP_LIMIT || activeByIp.getOrDefault(ip, 0) >= IP_LIMIT) return false;
        activeByIp.merge(ip, 1, Integer::sum);
        active++;
        return true;
    }

    synchronized void release(String ip) {
        activeByIp.computeIfPresent(ip, (key, count) -> count == 1 ? null : count - 1);
        active--;
    }

    private synchronized boolean allow(String user) {
        long now = System.nanoTime();
        long interval = TimeUnit.MINUTES.toNanos(1);
        quotas.values().removeIf(quota -> now - quota.from() >= interval);
        Quota quota = quotas.get(user);
        if (quota == null && quotas.size() >= 8192 || quota != null && quota.count() >= 30) return false;
        quotas.put(user, quota == null ? new Quota(now, 1) : new Quota(quota.from(), quota.count() + 1));
        return true;
    }

    Target resolve(Identity identity) throws IOException, InterruptedException {
        Object result = api.resolve(identity);
        if (result == null) return null;
        var row = obj(result);
        String version = str(row.get("versionId"));
        Problem problem = catalog.get(version);
        return problem == null ? null : new Target(str(row.get("userId")), version, problem);
    }

    ExamAttempt attempt(Target target, Identity identity, String ip, Instant started) {
        return allow(target.user()) && api.reserve() ? new ExamAttempt(api, target, identity, ip, started) : null;
    }

    private void accept(ServerSocket listener, int port, Set<String> types) {
        while (!closed) try {
            Socket socket = listener.accept();
            String ip = socket.getInetAddress().getHostAddress();
            if (!acquire(ip)) { socket.close(); continue; }
            peers.add(socket);
            try { workers.submit(() -> tcp(socket, ip, port, types)); }
            catch (RejectedExecutionException error) { peers.remove(socket); release(ip); socket.close(); }
        } catch (IOException error) {
            if (!closed) log("TCP listener " + port, error);
            return;
        }
    }

    private void tcp(Socket socket, String ip, int port, Set<String> types) {
        Instant started = Instant.now();
        long end = System.nanoTime() + SESSION_NANOS;
        var cutoff = timer.schedule(() -> closeSocket(socket), SESSION_NANOS, TimeUnit.NANOSECONDS);
        ExamAttempt attempt = null;
        try (socket) {
            socket.setSoTimeout(2500);
            var source = new PushbackInputStream(new BufferedInputStream(socket.getInputStream()), 1);
            String framing;
            if (types.size() == 1) framing = types.iterator().next();
            else {
                int marker = source.read();
                if (marker < 0) throw new EOFException();
                source.unread(marker);
                framing = marker == 0 ? "utf" : marker == 0xac ? "object" : types.contains("line") && !types.contains("bytes") ? "line" : "bytes";
                if (!types.contains(framing)) throw new Wire.Protocol();
            }
            var identityWire = new Wire(null, socket, source);
            identityWire.deadline = Math.min(end, System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(2500));
            var allowed = new AtomicReference<Class<?>>();
            Identity identity = Identify.read(identityWire, framing, allowed);
            Target target = resolve(identity);
            if (target == null || target.problem().registry().port() != port || !target.problem().registry().variant().startsWith("tcp-")
                    || !target.problem().flow().steps().getFirst().type().equals(framing)) { reject(); return; }
            attempt = attempt(target, identity, ip, started);
            if (attempt == null) return;
            identityWire.registry = target.problem().registry();
            identityWire.input.limit = Flow.FRAME;
            allowed.set(target.problem().registry().model());
            attempt.exchange(identityWire, random, end, timer);
        } catch (Exception error) {
            if (attempt == null) log("TCP định danh bị từ chối", error);
        } finally {
            cutoff.cancel(false);
            peers.remove(socket);
            release(ip);
        }
    }

    private void datagrams(DatagramSocket listener, int port) {
        var sessions = new ConcurrentHashMap<SocketAddress,BlockingQueue<byte[]>>();
        byte[] buffer = new byte[Wire.DATAGRAM];
        while (!closed) try {
            var packet = new DatagramPacket(buffer, buffer.length);
            listener.receive(packet);
            var address = packet.getSocketAddress();
            var queue = sessions.get(address);
            if (queue != null) {
                if (queue.remainingCapacity() > 0) queue.offer(Arrays.copyOf(buffer, packet.getLength()));
                continue;
            }
            String ip = packet.getAddress().getHostAddress();
            if (packet.getLength() > 74 || packet.getLength() < 11 || buffer[0] != ';') { reject(); continue; }
            if (sessions.size() >= UDP_LIMIT) continue;
            Identity identity;
            try { identity = Identity.parse(Wire.text(Arrays.copyOfRange(buffer, 1, packet.getLength()))); }
            catch (IOException error) { reject(); continue; }
            if (!acquire(ip)) continue;
            BlockingQueue<byte[]> inbox = new ArrayBlockingQueue<>(2);
            sessions.put(address, inbox);
            try { workers.submit(() -> udp(listener, port, address, ip, identity, inbox, sessions)); }
            catch (RejectedExecutionException error) { sessions.remove(address); release(ip); }
        } catch (IOException error) {
            if (!closed) log("UDP listener " + port, error);
            return;
        }
    }

    private void udp(DatagramSocket listener, int port, SocketAddress address, String ip, Identity identity,
                     BlockingQueue<byte[]> queue, Map<SocketAddress,BlockingQueue<byte[]>> sessions) {
        Instant started = Instant.now();
        long end = System.nanoTime() + SESSION_NANOS;
        try {
            Target target = resolve(identity);
            if (target == null || target.problem().registry().port() != port || !target.problem().registry().variant().startsWith("udp-")) { reject(); return; }
            ExamAttempt attempt = attempt(target, identity, ip, started);
            if (attempt != null) attempt.exchange(new Wire(target.problem().registry(), listener, address, queue), random, end, timer);
        } catch (Exception error) { log("UDP định danh bị từ chối", error); }
        finally { sessions.remove(address, queue); release(ip); }
    }

    static void reject() { log("Định danh hoặc cổng không hợp lệ", null); }

    private static final java.util.concurrent.atomic.AtomicLong NEXT_LOG = new java.util.concurrent.atomic.AtomicLong();
    static void log(String message, Exception error) {
        long now = System.currentTimeMillis(), next = NEXT_LOG.get();
        if (now >= next && NEXT_LOG.compareAndSet(next, now + 500)) {
            System.err.println(message + (error == null ? "" : ": " + error.getClass().getSimpleName()));
        }
    }

    private static void closeSocket(Socket socket) { try { socket.close(); } catch (IOException ignored) {} }

    @Override public synchronized void close() {
        if (closed) return;
        closed = true;
        for (var listener : listeners.reversed()) try { listener.close(); } catch (Exception ignored) {}
        peers.forEach(ExamServer::closeSocket);
        workers.shutdownNow();
        timer.shutdownNow();
        api.close();
    }

    private static final class Identify {
        static Identity read(Wire wire, String framing, AtomicReference<Class<?>> allowed) throws IOException, ClassNotFoundException {
            var input = new DataInputStream(wire.input);
            return switch (framing) {
                case "object" -> {
                    wire.startObjects();
                    wire.input.limit = 128;
                    wire.objectsIn = Wire.filtered(wire.input, allowed::get);
                    Object value = wire.objectsIn.readObject();
                    if (!(value instanceof String text)) throw new Wire.Protocol();
                    yield Identity.parse(text);
                }
                case "utf" -> {
                    wire.input.limit = 75;
                    yield Identity.parse(input.readUTF());
                }
                case "line", "bytes" -> {
                    wire.input.limit = 75;
                    var value = new ByteArrayOutputStream();
                    while (value.size() < 64) {
                        int next = input.readUnsignedByte();
                        if (next == ';') break;
                        value.write(next);
                    }
                    if (value.size() == 64 && input.readUnsignedByte() != ';') throw new Wire.Protocol();
                    value.write(';');
                    value.write(input.readNBytes(8));
                    if (framing.equals("line")) {
                        int newline = input.readUnsignedByte();
                        if (newline == '\r') newline = input.readUnsignedByte();
                        if (newline != '\n') throw new Wire.Protocol();
                    }
                    yield Identity.parse(Wire.text(value.toByteArray()));
                }
                default -> throw new Wire.Protocol();
            };
        }
    }
}
