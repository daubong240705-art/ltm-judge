package judge;

import com.sun.net.httpserver.*;
import java.io.*;
import java.lang.reflect.Proxy;
import java.net.*;
import java.rmi.Remote;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import javax.xml.stream.*;
import javax.xml.ws.Endpoint;
import static judge.Flow.*;

final class ExamRpc {
    private static final String SOAP = "http://schemas.xmlsoap.org/soap/envelope/";
    private static final String NAMESPACE = "http://medianews.vn/";
    private static final Set<Class<?>> BASE = Set.of(String.class, Number.class, Byte.class, Short.class, Integer.class,
            Long.class, Float.class, Double.class, Character.class, Boolean.class, ArrayList.class, List.class);
    private static final ObjectInputFilter SERIAL = ObjectInputFilter.Config.createFilter("maxdepth=8;maxrefs=128;maxbytes=262144;maxarray=16384;!*");
    private final ExamServer server;
    private final ConcurrentHashMap<Key, CallState> active = new ConcurrentHashMap<>();
    private final ThreadLocal<String> soapIp = new ThreadLocal<>();
    private final Semaphore rmiConnections = new Semaphore(ExamServer.RPC_LIMIT);
    private final Map<String,Integer> rmiIps = new HashMap<>();

    ExamRpc(ExamServer server) { this.server = server; }

    static void configure(String host, Collection<ExamServer.Problem> problems) {
        System.setProperty("java.rmi.server.hostname", host);
        System.setProperty("java.rmi.server.useCodebaseOnly", "true");
        System.setProperty("sun.rmi.server.suppressStackTraces", "true");
        System.setProperty("sun.rmi.registry.registryFilter", "maxdepth=2;maxrefs=8;maxbytes=1024;!*");
        System.setProperty("sun.rmi.transport.tcp.readTimeout", "5000");
        System.setProperty("sun.rmi.transport.tcp.handshakeTimeout", "5000");
        System.setProperty("sun.rmi.transport.tcp.maxConnectionThreads", "64");
        System.setProperty("jdk.httpserver.maxConnections", "64");
        System.setProperty("sun.net.httpserver.maxReqTime", "5");
        System.setProperty("sun.net.httpserver.maxRspTime", "5");
        System.setProperty("sun.net.httpserver.idleInterval", "5");
        System.setProperty("com.sun.xml.ws.fault.SOAPFaultBuilder.captureStackTrace", "false");
        System.setProperty("javax.xml.accessExternalDTD", "");
        System.setProperty("javax.xml.accessExternalSchema", "");
        String models = problems.stream().map(problem -> problem.registry().model()).filter(Objects::nonNull)
                .map(Class::getName).distinct().reduce("", (names, name) -> names + name + ";");
        String pattern = "maxdepth=8;maxrefs=128;maxbytes=262144;maxarray=16384;java.lang.String;java.lang.Number;java.lang.Integer;"
                + "java.lang.Long;java.lang.Short;java.lang.Byte;java.lang.Float;java.lang.Double;java.lang.Boolean;java.lang.Character;"
                + "java.util.ArrayList;java.util.List;" + models + "!*";
        System.setProperty("jdk.serialFilter", pattern);
        if (ObjectInputFilter.Config.getSerialFilter() == null) ObjectInputFilter.Config.setSerialFilter(ObjectInputFilter.Config.createFilter(pattern));
    }

    private record Key(int port, String service, ExamServer.Identity identity, String ip) {}

    private final class CallState {
        final Key key;
        final long started = System.nanoTime();
        final Instant instant = Instant.now();
        ExamAttempt attempt;
        RpcSession.Plan plan;
        ScheduledFuture<?> timeout;
        int index;

        CallState(Key key) { this.key = key; }

        synchronized Object call(String method, Object value) {
            if (active.get(key) != this) return null;
            try {
                if (attempt == null) {
                    var target = server.resolve(key.identity());
                    if (target == null || !RpcSession.applies(target.problem().registry())
                            || key.port() != target.problem().registry().port()
                            || !key.service().equals(target.problem().flow().steps().getFirst().data().get("service"))) {
                        ExamServer.reject(); finish(null); return null;
                    }
                    attempt = server.attempt(target, key.identity(), key.ip(), instant);
                    if (attempt == null) { finish(null); return null; }
                    var spec = target.problem().registry().spec();
                    var data = spec.generate(new Random(server.random.nextLong()));
                    plan = RpcSession.plan(target.problem().flow(), data.bindings(), spec.expected(data).bindings(),
                            key.identity().student(), key.identity().code(), false);
                    if (System.nanoTime() - started >= ExamServer.SESSION_NANOS) { finish("TLE"); return null; }
                }
                var call = plan.calls().get(index);
                String name = call.step().name();
                if (System.nanoTime() - started >= ExamServer.SESSION_NANOS) { finish("TLE"); return null; }
                if (!method.equals(call.step().data().get("method"))) {
                    attempt.event(method, "Protocol Error"); finish("Protocol Error"); return null;
                }
                boolean request = call.step().type().equals("request");
                if (request) attempt.input(name, call.value());
                else {
                    attempt.expected(name, call.value());
                    attempt.submitted(name, value);
                    String verdict = "OK";
                    try {
                        Object rule = call.step().data().get("compare");
                        if (!matches(attempt.target.problem().registry(), rule, prepareCompare(rule, value), call.comparison())) verdict = "WA";
                    } catch (IllegalArgumentException | ClassCastException | NullPointerException error) { verdict = "Format Error"; }
                    if (!verdict.equals("OK")) { attempt.event(name, verdict); finish(verdict); return null; }
                }
                attempt.event(name, "OK");
                if (++index == plan.calls().size()) finish("AC");
                else {
                    if (timeout != null) timeout.cancel(false);
                    long remaining = ExamServer.SESSION_NANOS - (System.nanoTime() - started);
                    long wait = Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(plan.calls().get(index).step().timeout()));
                    int position = index;
                    timeout = server.timer.schedule(() -> timeout(position), Math.max(0, wait), TimeUnit.NANOSECONDS);
                }
                return request ? call.value() : null;
            } catch (IOException | InterruptedException | RuntimeException error) {
                ExamServer.log("Không thể xử lý lời gọi luyện thi", error);
                finish(attempt == null ? null : "Judge Error");
                return null;
            }
        }

        synchronized void timeout(int position) {
            if (index != position || active.get(key) != this) return;
            attempt.event(plan.calls().get(index).step().name(), "TLE");
            finish("TLE");
        }

        private void finish(String verdict) {
            if (timeout != null) timeout.cancel(false);
            if (verdict != null) attempt.finish(verdict);
            if (active.remove(key, this)) server.release(key.ip());
        }
    }

    private Object dispatch(int port, String ip, String service, String method, String student, String code, Object value, boolean request) {
        if (ip == null || !ExamServer.Identity.valid(student, code)) { ExamServer.reject(); return null; }
        Key key = new Key(port, service, new ExamServer.Identity(student, code), ip);
        CallState state = active.get(key);
        if (state == null) {
            if (!request || !server.acquire(ip)) return null;
            var candidate = new CallState(key);
            state = active.putIfAbsent(key, candidate);
            if (state == null) state = candidate;
            else server.release(ip);
        }
        return state.call(method, value);
    }

    AutoCloseable openRmi(int port, List<ExamServer.Problem> problems) throws IOException {
        RMIServerSocketFactory sockets = RmiListener::new;
        var registry = LocateRegistry.createRegistry(port, null, sockets);
        List<Remote> exports = new ArrayList<>(List.of(registry));
        AutoCloseable cleanup = () -> {
            for (Remote remote : exports.reversed()) {
                try { UnicastRemoteObject.unexportObject(remote, true); } catch (java.rmi.NoSuchObjectException ignored) {}
            }
        };
        try {
            var models = new TreeMap<String,Set<Class<?>>>();
            for (var problem : problems) {
                var allowed = models.computeIfAbsent(RmiServer.binding(problem.registry().variant()), key -> new HashSet<>());
                if (problem.registry().model() != null) allowed.add(problem.registry().model());
            }
            for (var entry : models.entrySet()) {
                String service = entry.getKey();
                Class<?> contract = RmiServer.contract(service);
                Remote implementation = (Remote) Proxy.newProxyInstance(contract.getClassLoader(), new Class<?>[]{contract},
                        (proxy, method, args) -> switch (method.getName()) {
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == args[0];
                            case "toString" -> service;
                            default -> dispatch(port, RemoteServer.getClientHost(), service, method.getName(), (String) args[0], (String) args[1],
                                    args.length == 3 ? args[2] : null, args.length == 2);
                        });
                var stub = UnicastRemoteObject.exportObject(implementation, RmiServer.exportPort(port), null, sockets, info -> filter(info, entry.getValue()));
                exports.add(implementation);
                registry.rebind(service, stub);
            }
            return cleanup;
        } catch (IOException | RuntimeException error) {
            try { cleanup.close(); } catch (Exception ignored) {}
            throw error;
        }
    }

    private static ObjectInputFilter.Status filter(ObjectInputFilter.FilterInfo info, Set<Class<?>> models) {
        Class<?> type = info.serialClass();
        if (type == null) return SERIAL.checkInput(info);
        if (info.depth() > 8 || info.references() > 128 || info.streamBytes() > FRAME || info.arrayLength() > 16384)
            return ObjectInputFilter.Status.REJECTED;
        return BASE.contains(type) || models.contains(type) || type == Object[].class && info.arrayLength() >= 0
                || type.isArray() && type.componentType().isPrimitive()
                ? ObjectInputFilter.Status.ALLOWED : ObjectInputFilter.Status.REJECTED;
    }

    private final class RmiListener extends ServerSocket {
        RmiListener(int port) throws IOException {
            setReuseAddress(true);
            bind(new InetSocketAddress(server.config.bind(), port), ExamServer.RPC_LIMIT);
        }

        @Override public Socket accept() throws IOException {
            while (true) {
                var socket = new LimitedSocket();
                try {
                    implAccept(socket);
                    String ip = socket.getInetAddress().getHostAddress();
                    synchronized (rmiIps) {
                        if (rmiIps.getOrDefault(ip, 0) < ExamServer.IP_LIMIT && rmiConnections.tryAcquire()) {
                            rmiIps.merge(ip, 1, Integer::sum);
                            socket.ip = ip;
                        }
                    }
                    if (socket.ip != null) {
                        socket.setSoTimeout(5000);
                        socket.lifetime = server.timer.schedule(socket::terminate, 5, TimeUnit.SECONDS);
                        return socket;
                    }
                } catch (IOException error) { socket.close(); throw error; }
                socket.close();
            }
        }
    }

    private final class LimitedSocket extends Socket {
        String ip;
        ScheduledFuture<?> lifetime;
        private InputStream bounded;

        @Override public synchronized InputStream getInputStream() throws IOException {
            if (bounded == null) bounded = new FilterInputStream(super.getInputStream()) {
                private int remaining = FRAME;
                @Override public int read() throws IOException {
                    if (remaining <= 0) throw new EOFException();
                    int value = super.read();
                    if (value >= 0) remaining--;
                    return value;
                }
                @Override public int read(byte[] bytes, int offset, int length) throws IOException {
                    if (remaining <= 0) throw new EOFException();
                    int count = super.read(bytes, offset, Math.min(length, remaining));
                    if (count > 0) remaining -= count;
                    return count;
                }
                @Override public long skip(long length) throws IOException {
                    long count = super.skip(Math.min(length, remaining));
                    remaining -= (int) count;
                    return count;
                }
            };
            return bounded;
        }

        void terminate() { try { close(); } catch (IOException ignored) {} }

        @Override public synchronized void close() throws IOException {
            try { super.close(); }
            finally {
                if (lifetime != null) lifetime.cancel(false);
                if (ip != null) {
                    synchronized (rmiIps) { rmiIps.computeIfPresent(ip, (key, count) -> count == 1 ? null : count - 1); }
                    rmiConnections.release();
                    ip = null;
                }
            }
        }
    }

    AutoCloseable openSoap(int port, List<ExamServer.Problem> problems) throws IOException {
        var http = HttpServer.create(new InetSocketAddress(server.config.bind(), port), ExamServer.RPC_LIMIT);
        var workers = new ThreadPoolExecutor(8, 8, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(32), Thread.ofVirtual().factory());
        var methods = new TreeMap<String,Map<String,Boolean>>();
        for (var problem : problems) for (Step step : problem.flow().steps()) {
            methods.computeIfAbsent((String) step.data().get("service"), key -> new HashMap<>())
                    .put((String) step.data().get("method"), step.type().equals("request"));
        }
        List<Endpoint> endpoints = new ArrayList<>();
        AutoCloseable cleanup = () -> {
            http.stop(0);
            endpoints.forEach(Endpoint::stop);
            workers.shutdownNow();
        };
        try {
            http.setExecutor(workers);
            for (var entry : methods.entrySet()) {
                String service = entry.getKey(), path = SoapServer.path(port, service);
                var endpoint = SoapServer.endpoint((name, method, student, code, value) -> {
                    boolean request = entry.getValue().getOrDefault(method, false);
                    Object result = dispatch(port, soapIp.get(), name, method, student, code, value, request);
                    if (request && result == null) throw new javax.xml.ws.soap.SOAPFaultException(soapFault());
                    return result;
                }, service);
                endpoints.add(endpoint);
                var context = http.createContext(path);
                context.getFilters().add(Filter.adaptRequest("Canonical exam service address", request -> request
                        .with("X-Forwarded-Host", List.of(server.config.host() + ":" + port))
                        .with("X-Forwarded-Proto", List.of("http"))));
                context.getFilters().add(new Filter() {
                    @Override public String description() { return "Exam SOAP envelope and peer limits"; }
                    @Override public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
                        filterSoap(exchange, chain, path, entry.getValue());
                    }
                });
                endpoint.publish(context);
            }
            http.start();
            return cleanup;
        } catch (RuntimeException error) {
            try { cleanup.close(); } catch (Exception ignored) {}
            throw error;
        }
    }

    private static javax.xml.soap.SOAPFault soapFault() {
        try { return javax.xml.soap.SOAPFactory.newInstance().createFault("Định danh hoặc lời gọi không hợp lệ.", new javax.xml.namespace.QName(SOAP, "Client")); }
        catch (javax.xml.soap.SOAPException error) { throw new IllegalStateException(); }
    }

    private void filterSoap(HttpExchange exchange, Filter.Chain chain, String path, Map<String,Boolean> methods) throws IOException {
        String ip = exchange.getRemoteAddress().getAddress().getHostAddress();
        if (!exchange.getRequestURI().getPath().equals(path)) { refuse(exchange, 404); return; }
        if (!server.acquire(ip)) { refuse(exchange, 429); return; }
        var cutoff = server.timer.schedule(exchange::close, 5, TimeUnit.SECONDS);
        try {
            if (exchange.getRequestMethod().equals("POST")) {
                String type = exchange.getRequestHeaders().getFirst("Content-Type");
                if (type == null || !type.toLowerCase(Locale.ROOT).matches("text/xml(?:\\s*;\\s*charset\\s*=\\s*(?:utf-8|\"utf-8\"))?")) {
                    refuse(exchange, 415); return;
                }
                byte[] bytes = exchange.getRequestBody().readNBytes(32769);
                if (bytes.length > 32768 || !validXml(bytes, methods)) { refuse(exchange, 400); return; }
                exchange.setStreams(new ByteArrayInputStream(bytes), null);
            } else if (!exchange.getRequestMethod().equals("GET")) { refuse(exchange, 405); return; }
            soapIp.set(ip);
            chain.doFilter(exchange);
        } finally {
            soapIp.remove();
            cutoff.cancel(false);
            server.release(ip);
        }
    }

    private static void refuse(HttpExchange exchange, int status) throws IOException {
        try (exchange) { exchange.sendResponseHeaders(status, -1); }
    }

    private static boolean validXml(byte[] bytes, Map<String,Boolean> methods) {
        try {
            var factory = XMLInputFactory.newDefaultFactory();
            factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
            factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
            var xml = factory.createXMLStreamReader(new StringReader(Wire.text(bytes)));
            try {
                if (xml.getCharacterEncodingScheme() != null && !xml.getCharacterEncodingScheme().equalsIgnoreCase("UTF-8")) return false;
                int depth = 0, count = 0, operations = 0;
                while (xml.hasNext()) {
                    int event = xml.next();
                    if (event == XMLStreamConstants.DTD || event == XMLStreamConstants.ENTITY_REFERENCE) return false;
                    if (event == XMLStreamConstants.START_ELEMENT) {
                        if (++depth > 7 || ++count > 2048 || xml.getAttributeCount() != 0) return false;
                        if (depth == 1 && !(SOAP.equals(xml.getNamespaceURI()) && xml.getLocalName().equals("Envelope"))) return false;
                        if (depth == 2 && !(SOAP.equals(xml.getNamespaceURI()) && xml.getLocalName().equals("Body"))) return false;
                        if (depth == 3 && (++operations != 1 || !NAMESPACE.equals(xml.getNamespaceURI()) || !methods.containsKey(xml.getLocalName()))) return false;
                        if (depth > 3 && xml.getNamespaceURI() != null && !xml.getNamespaceURI().isEmpty()) return false;
                    } else if (event == XMLStreamConstants.END_ELEMENT) depth--;
                }
                return operations == 1;
            } finally { xml.close(); }
        } catch (XMLStreamException | java.nio.charset.CharacterCodingException error) { return false; }
    }
}
