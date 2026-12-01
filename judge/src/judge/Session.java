package judge;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static judge.Flow.*;
import static judge.Json.*;
import static judge.Submission.elapsed;

final class Session {
    record Exchange(Action action, Object value, Object comparison, byte[] payload, byte[] id, int length) {}
    record Plan(boolean hidden, List<Exchange> exchanges) {}
    record Limits(int compileMs, int acceptMs, int sessionMs, int heapMb) {}
    private static final ScheduledThreadPoolExecutor TIMER = new ScheduledThreadPoolExecutor(1, Thread.ofVirtual().factory());
    static { TIMER.setRemoveOnCancelPolicy(true); }

    static Plan plan(Registry registry, Flow flow, Map<String,Object> input, Map<String,Object> expected, String identity, boolean hidden) throws IOException {
        List<Exchange> exchanges = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        boolean readEof = false, writeEof = false;
        for (Action action : flow.actions(input)) {
            Step step = action.step();
            boolean send = step.op().equals("send");
            boolean close = step.op().equals("expectClose");
            require(close || (send ? !writeEof : !readEof));
            Object value = switch (step.op()) {
                case "expectCode" -> registry.variant().startsWith("udp") ? ";" + identity : identity;
                case "expectClose" -> null;
                default -> resolve(step.data().get("value"), send ? input : expected, action.index());
            };
            if (step.data().containsKey("model")) require(registry.model().isInstance(value));
            byte[] payload = close ? new byte[0] : Wire.encode(step, value);
            require(payload.length <= FRAME);
            if (step.type().equals("line")) require(!str(value).contains("\r") && !str(value).contains("\n"));
            int length = 0;
            if (step.type().equals("bytes")) {
                switch (frameMode(step)) {
                    case "fixedBytes" -> {
                        length = frameLength(step, input, action.index());
                        require(payload.length == length);
                    }
                    case "delimiter" -> require(!new String(Wire.bytes(value), java.nio.charset.StandardCharsets.UTF_8)
                            .contains(str(obj(step.data().get("framing")).get("delimiter"))));
                    case "eof" -> { if (send) writeEof = true; else readEof = true; }
                }
            }
            byte[] id = null;
            if (step.data().containsKey("requestId")) {
                String key = str(obj(step.data().get("requestId")).get("key"));
                if (send) {
                    ids.add(key);
                    Object request = Objects.requireNonNull(input.get(key));
                    if (request instanceof List<?> list) request = list.get(action.index());
                    if (step.type().equals("udpObject")) {
                        id = (byte[]) request; require(id.length == 8);
                    } else {
                        String text = str(request); require(!text.isEmpty() && !text.contains(";"));
                        id = Wire.bytes(text + ";");
                    }
                    require(id.length + payload.length <= Wire.DATAGRAM);
                } else require(ids.contains(key));
            }
            Object parsed = close ? null : layout(registry, step, value);
            Object comparison = send || close || step.op().equals("expectCode") ? null : prepareCompare(step.data().get("compare"), parsed);
            exchanges.add(new Exchange(action, value, comparison, payload, id, length));
            require(exchanges.size() <= 131072);
        }
        return new Plan(hidden, List.copyOf(exchanges));
    }

    static Map<String,Object> run(Registry registry, Flow flow, Plan plan, Limits limits, InetAddress bind,
                                   java.nio.file.Path classes, java.nio.file.Path cwd, String main, int ordinal, boolean sandbox) throws Exception {
        long start = System.nanoTime();
        long end = start + TimeUnit.MILLISECONDS.toNanos(Math.min(flow.timeout(), limits.sessionMs()));
        List<Object> events = new ArrayList<>();
        String verdict = "AC", diagnostic = "OK";
        try (Wire wire = new Wire(registry, bind);
             var child = new Submission.Child(sandbox
                     ? List.of("/usr/bin/python3", "-I", "/opt/judge/launcher.py", "client", classes.toString(), Integer.toString(limits.heapMb()), main)
                     : List.of(Submission.jdk("java"), "-Xmx" + limits.heapMb() + "m", "-Dfile.encoding=UTF-8",
                               "-classpath", classes.toString(), main), cwd)) {
            long acceptEnd = start + TimeUnit.MILLISECONDS.toNanos(limits.acceptMs());
            AtomicBoolean timed = new AtomicBoolean();
            Exchange current = plan.exchanges().getFirst();
            long groupEnd = end;
            Step group = null;
            try {
                wire.deadline = Math.min(end, acceptEnd);
                guard(wire, timed, wire::accept);
                for (Exchange exchange : plan.exchanges()) {
                    current = exchange;
                    var action = exchange.action();
                    Step step = action.step();
                    boolean identity = step.op().equals("expectCode");
                    if (group != action.group()) {
                        group = action.group();
                        groupEnd = group == null ? end : System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(group.timeout());
                    }
                    wire.deadline = Math.min(Math.min(end, groupEnd), System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(step.timeout()));
                    if (identity && wire.isDatagram()) wire.deadline = Math.min(wire.deadline, acceptEnd);
                    wire.input.record.reset();
                    wire.sent = null;
                    Object observed = guard(wire, timed, () -> {
                        if (step.op().equals("send")) {
                            wire.send(step, exchange.value(), exchange.payload(), exchange.id());
                            return exchange.value();
                        }
                        if (identity) wire.handshake();
                        return wire.read(step, exchange.length(), flow.crlf(), exchange.value());
                    });
                    if (identity && !exchange.value().equals(observed)) throw new Fault("Protocol Error", "IDENTITY", null);
                    if (step.op().equals("expect")) {
                        Object parsed;
                        try { parsed = prepareCompare(step.data().get("compare"), layout(registry, step, observed)); }
                        catch (IllegalArgumentException | ClassCastException error) { throw new Fault("Format Error", "LAYOUT", observed); }
                        if (!matches(registry, step.data().get("compare"), parsed, exchange.comparison())) throw new Fault("WA", "VALUE", observed);
                    }
                    if (!plan.hidden()) event(events, start, current, wire, "OK", observed, false);
                }
                current = null;
                long remaining = Math.max(0, end - System.nanoTime());
                if (!child.process.waitFor(remaining, TimeUnit.NANOSECONDS)) throw new Fault("TLE", "DEADLINE", null);
                if (child.process.exitValue() != 0) throw new Fault("RE", "CLIENT_EXIT", null);
            } catch (Fault error) {
                verdict = error.verdict; diagnostic = error.code;
                if (!plan.hidden()) event(events, start, current, wire, diagnostic, error.observed, true);
            } catch (IOException | ClassNotFoundException error) {
                boolean timeout = timed.get() || error instanceof SocketTimeoutException;
                boolean partial = wire.input.record.size() > 0;
                boolean badFrame = error instanceof Wire.Protocol || error instanceof ObjectStreamException
                        || error instanceof java.nio.charset.CharacterCodingException || error instanceof ClassNotFoundException
                        || error instanceof UTFDataFormatException;
                boolean exited = timeout ? child.exitAt < wire.deadline
                        : !child.process.isAlive() || (!badFrame && !partial && child.process.waitFor(100, TimeUnit.MILLISECONDS));
                if (badFrame || !timeout && partial) { verdict = "Protocol Error"; diagnostic = "FRAME"; }
                else if (exited && child.process.exitValue() != 0) { verdict = "RE"; diagnostic = "CLIENT_EXIT"; }
                else if (timeout && !wire.peer) {
                    if (sandbox && !child.process.waitFor(Math.max(0, end - System.nanoTime()), TimeUnit.NANOSECONDS)) {
                        verdict = "TLE"; diagnostic = "DEADLINE";
                    } else if (sandbox && child.process.exitValue() != 0) {
                        verdict = "RE"; diagnostic = "CLIENT_EXIT";
                    } else { verdict = "Connection Error"; diagnostic = "NO_PEER"; }
                }
                else if (timeout && wire.deadline >= end) { verdict = "TLE"; diagnostic = "DEADLINE"; }
                else if (timeout || error instanceof EOFException) { verdict = "Protocol Error"; diagnostic = timeout ? "STEP_TIMEOUT" : "EARLY_EOF"; }
                else if (error instanceof SocketException && wire.peer && wire.socket != null) { verdict = "Connection Error"; diagnostic = "CONNECTION"; }
                else { verdict = "Judge Error"; diagnostic = "IO"; }
                if (!plan.hidden()) event(events, start, current, wire, diagnostic, null, true);
            }
            child.stop();
            long duration = elapsed(start);
            var result = map("ordinal", ordinal, "visibility", plan.hidden() ? "hidden" : "public", "verdict", verdict,
                    "elapsedMs", plan.hidden() ? (duration + 50) / 100 * 100 : duration,
                    "diagnosticCode", plan.hidden() && !verdict.equals("AC") ? "TEST_FAILED" : diagnostic);
            if (!plan.hidden()) {
                child.logs(result, "");
                result.put("events", events);
                result.put("eventsTruncated", events.size() >= 128);
            }
            return result;
        }
    }

    private interface Operation<Value> { Value run() throws IOException, ClassNotFoundException; }
    private static <Value> Value guard(Wire wire, AtomicBoolean timed, Operation<Value> operation) throws IOException, ClassNotFoundException {
        AtomicBoolean finished = new AtomicBoolean();
        var handle = TIMER.schedule(() -> {
            if (finished.compareAndSet(false, true)) { timed.set(true); wire.close(); }
        }, Math.max(0, wire.deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
        try {
            wire.remaining();
            var value = operation.run();
            wire.remaining();
            if (!finished.compareAndSet(false, true)) throw new SocketTimeoutException();
            return value;
        } finally { finished.set(true); handle.cancel(false); }
    }
    private static void guard(Wire wire, AtomicBoolean timed, RunnableIO operation) throws IOException, ClassNotFoundException {
        guard(wire, timed, () -> { operation.run(); return null; });
    }
    private interface RunnableIO { void run() throws IOException; }
    private static void event(List<Object> events, long start, Exchange exchange, Wire wire, String status, Object value, boolean failed) {
        if (events.size() == 128) return;
        Step step = exchange == null ? null : exchange.action().step();
        boolean send = step != null && step.op().equals("send");
        boolean identity = step != null && step.op().equals("expectCode");
        boolean requestId = step != null && step.data().containsKey("requestId");
        boolean redact = identity || requestId && failed;
        byte[] raw = step == null ? new byte[0] : send && wire.sent != null ? wire.sent : wire.input.record.toByteArray();
        if (requestId && !redact) {
            int idLength = send ? exchange.id().length : wire.ids.get(str(obj(step.data().get("requestId")).get("key"))).length;
            raw = Arrays.copyOfRange(raw, idLength, raw.length);
        }
        String preview = identity ? "[redacted]" : preview(value);
        var info = map("seq", events.size() + 1, "elapsedMs", elapsed(start), "step", step == null ? "exit" : step.name(),
                "direction", step == null || step.op().equals("expectClose") ? "system" : send ? "S->C" : "C->S",
                "type", step == null ? "exit" : step.type(), "status", failed ? "error" : "ok", "diagnosticCode", status,
                "valuePreview", preview, "hexPreview", redact ? "" : HexFormat.of().formatHex(raw, 0, Math.min(256, raw.length)),
                "byteLength", redact ? 0 : raw.length, "truncated", !redact && raw.length > 256 || preview.length() >= 256);
        if (failed && step != null && step.op().equals("expect")) info.put("expectedPreview", preview(exchange.value()));
        if (exchange != null && exchange.action().index() >= 0) info.put("iteration", exchange.action().index());
        events.add(info);
    }
    private static String preview(Object value) {
        String text = value == null ? "" : value instanceof byte[] bytes ? HexFormat.of().formatHex(bytes, 0, Math.min(128, bytes.length)) : value.toString();
        int end = 0, bytes = 0;
        while (end < text.length()) {
            int point = text.codePointAt(end);
            bytes += point < 128 ? 1 : point < 2048 ? 2 : point < 65536 ? 3 : 4;
            if (bytes > 256) break;
            end += Character.charCount(point);
        }
        return text.substring(0, end);
    }
    private static final class Fault extends Exception {
        final String verdict, code;
        final Object observed;
        Fault(String verdict, String code, Object observed) { this.verdict = verdict; this.code = code; this.observed = observed; }
    }
}
