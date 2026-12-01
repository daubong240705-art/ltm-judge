package judge;

import java.io.*;
import java.lang.reflect.Array;
import java.lang.reflect.Modifier;
import java.net.*;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import static judge.Flow.*;
import static judge.Json.*;

final class ExamAttempt {
    private final ExamApi api;
    final ExamServer.Target target;
    private final ExamServer.Identity identity;
    final String ip;
    private final Instant started;
    private final String id = UUID.randomUUID().toString();
    private final StringBuilder input = new StringBuilder(), expected = new StringBuilder(), submitted = new StringBuilder();
    private final List<Object> events = new ArrayList<>();
    private boolean finished;

    ExamAttempt(ExamApi api, ExamServer.Target target, ExamServer.Identity identity, String ip, Instant started) {
        this.api = api;
        this.target = target;
        this.identity = identity;
        this.ip = ip;
        this.started = started;
        event("identity", "OK");
    }

    void exchange(Wire wire, Random random, long end, ScheduledExecutorService timer) {
        String stepName = "plan", verdict = "AC";
        try (wire) {
            var spec = wire.registry.spec();
            var data = spec.generate(new Random(random.nextLong()));
            var bindings = new HashMap<>(data.bindings());
            bindings.put("identityBytes", Wire.bytes(identity.wire()).length);
            Flow flow = target.problem().flow();
            var plan = Session.plan(wire.registry, flow, bindings, spec.expected(data).bindings(), identity.wire(), false);
            end = Math.min(end, System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(flow.timeout()));
            Flow.Step group = null;
            long groupEnd = end;
            for (var exchange : plan.exchanges()) {
                var action = exchange.action();
                Step step = action.step();
                if (step.op().equals("expectCode")) continue;
                stepName = step.name();
                if (group != action.group()) {
                    group = action.group();
                    groupEnd = group == null ? end : System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(group.timeout());
                }
                wire.deadline = Math.min(Math.min(end, groupEnd), System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(step.timeout()));
                wire.input.record.reset();
                wire.sent = null;
                if (step.op().equals("send")) {
                    var cutoff = wire.isDatagram() ? null : timer.schedule(wire::close,
                            Math.max(0, wire.deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
                    try { wire.send(step, exchange.value(), exchange.payload(), exchange.id()); }
                    finally { if (cutoff != null) cutoff.cancel(false); }
                    input(stepName, step.type().equals("bytes") ? wire.sent : exchange.value());
                } else {
                    boolean bytes = step.type().equals("bytes");
                    if (step.op().equals("expect")) expected(stepName, bytes ? exchange.payload() : exchange.value());
                    Object observed = wire.read(step, exchange.length(), flow.crlf(), exchange.value());
                    if (step.op().equals("expect")) {
                        submitted(stepName, bytes ? wire.input.record.toByteArray() : observed);
                        Object parsed;
                        try { parsed = prepareCompare(step.data().get("compare"), layout(wire.registry, step, observed)); }
                        catch (IllegalArgumentException | ClassCastException error) { verdict = "Format Error"; break; }
                        if (!matches(wire.registry, step.data().get("compare"), parsed, exchange.comparison())) { verdict = "WA"; break; }
                    }
                }
                event(stepName, "OK");
            }
        } catch (SocketTimeoutException error) { verdict = "TLE"; }
        catch (Wire.Protocol | ObjectStreamException | CharacterCodingException | UTFDataFormatException | ClassNotFoundException error) {
            verdict = "Protocol Error";
        } catch (IOException error) {
            verdict = wire.deadline != 0 && System.nanoTime() >= wire.deadline ? "TLE" : "Connection Error";
        }
        catch (RuntimeException error) { verdict = "Judge Error"; ExamServer.log("Lỗi khi chấm", error); }
        finally {
            if (!verdict.equals("AC")) event(stepName, verdict);
            finish(verdict);
        }
    }

    void input(String step, Object value) { append(input, step, value); }
    void expected(String step, Object value) { append(expected, step, value); }
    void submitted(String step, Object value) { append(submitted, step, value); }
    void event(String step, String status) {
        if (events.size() >= 32) {
            if (status.equals("OK")) return;
            events.removeLast();
        }
        events.add(map("step", clip(step, 128), "status", status));
    }

    synchronized void finish(String verdict) {
        if (finished) return;
        finished = true;
        Instant end = Instant.now();
        api.enqueue(map("id", id, "userId", target.user(), "versionId", target.version(), "qCode", identity.code(),
                "clientIp", ip, "startedAt", started.toString(), "finishedAt", (end.isBefore(started) ? started : end).toString(),
                "verdict", verdict, "inputText", input.toString(), "expectedText", expected.toString(),
                "submittedText", submitted.toString(), "events", events));
    }

    private static void append(StringBuilder buffer, String step, Object value) {
        int remaining = 4096 - buffer.length();
        if (remaining > 0) buffer.append(clip(step + ": " + preview(value, 0) + "\n", remaining));
    }

    private static String clip(String value, int limit) {
        value = value.replace("\0", "\\0");
        if (value.length() <= limit) return value;
        int end = Math.max(0, limit - 1);
        if (end > 0 && Character.isHighSurrogate(value.charAt(end - 1))) end--;
        return value.substring(0, end) + "…";
    }

    private static String preview(Object value, int depth) {
        if (value == null || value instanceof Number || value instanceof Character || value instanceof Boolean || value instanceof String)
            return clip(String.valueOf(value), 1024);
        if (value instanceof byte[] raw) {
            int size = Math.min(96, raw.length);
            return clip(new String(raw, 0, size, StandardCharsets.UTF_8), 128) + " [hex "
                    + HexFormat.ofDelimiter(" ").formatHex(raw, 0, size) + (size < raw.length ? " …]" : "]");
        }
        // Ngày giờ của WS (dateTime): hiển thị dạng yyyy-MM-dd cho dễ đọc thay vì XMLGregorianCalendarImpl{}.
        if (value instanceof javax.xml.datatype.XMLGregorianCalendar calendar)
            return String.format("%04d-%02d-%02d", calendar.getYear(), calendar.getMonth(), calendar.getDay());
        if (value instanceof java.time.temporal.TemporalAccessor || value instanceof java.util.Date) return String.valueOf(value);
        if (depth >= 3) return "…";
        if (value.getClass().isArray() || value instanceof List<?>) {
            var items = new StringJoiner(", ", "[", "]");
            int count = value instanceof List<?> list ? list.size() : Array.getLength(value);
            for (int index = 0; index < Math.min(count, 24); index++) {
                items.add(preview(value instanceof List<?> list ? list.get(index) : Array.get(value, index), depth + 1));
            }
            if (count > 24) items.add("…");
            return clip(items.toString(), 1024);
        }
        var fields = new StringJoiner(", ", value.getClass().getSimpleName() + "{", "}");
        for (var field : value.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic() || !field.trySetAccessible()) continue;
            try { fields.add(field.getName() + "=" + preview(field.get(value), depth + 1)); }
            catch (IllegalAccessException ignored) { }
        }
        return clip(fields.toString(), 1024);
    }
}
