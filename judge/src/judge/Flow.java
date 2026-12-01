package judge;

import java.util.*;
import java.io.*;
import java.math.*;
import static judge.Json.*;

record Flow(int timeout, boolean crlf, List<Step> steps) {
    record Step(String op, String name, String type, int timeout, Map<String,Object> data, List<Step> children) {}
    record Action(Step step, int index, Step group) {}
    static final int FRAME = 262144;

    static void require(boolean condition) { if (!condition) throw new IllegalArgumentException(); }
    static String key(Object value) { String key = str(value); require(key.matches("[A-Za-z][A-Za-z0-9_]{0,63}")); return key; }
    static void fields(Map<String,Object> value, String allowed) {
        require(Set.of(allowed.split(" ")).containsAll(value.keySet()));
    }
    static int limit(Object value, int min, int max) {
        int result = integer(value); require(result >= min && result <= max); return result;
    }
    static Flow load(Object json, Registry registry) {
        var root = obj(json);
        fields(root, "schemaVersion problemId variant port timeoutMs charset lineEndings steps");
        require(integer(root.get("schemaVersion")) == 1 && registry.id().equals(root.get("problemId"))
                && registry.variant().equals(root.get("variant")) && registry.port() == integer(root.get("port")));
        require("UTF-8".equals(root.getOrDefault("charset", "UTF-8")));
        boolean line = registry.variant().equals("tcp-char");
        require(line == root.containsKey("lineEndings"));
        String endings = str(root.getOrDefault("lineEndings", "lf"));
        require(Set.of("lf", "lfOrCrLf").contains(endings));
        List<?> raw = list(root.get("steps"));
        if (RpcSession.applies(registry)) {
            require(raw.size() >= 2 && raw.size() <= 128);
            var calls = new ArrayList<Step>();
            Set<String> names = new HashSet<>();
            for (Object item : raw) {
                var data = obj(item);
                fields(data, "op name service method direction value compare timeoutMs");
                require("call".equals(data.get("op")));
                String name = key(data.get("name"));
                require(names.add(name));
                String direction = str(data.get("direction"));
                require(Set.of("request", "submit").contains(direction));
                require(data.containsKey("compare") == direction.equals("submit"));
                if (data.containsKey("compare")) validateCompare(data.get("compare"), registry);
                RpcSession.validate(registry, key(data.get("service")), key(data.get("method")), direction);
                ref(data.get("value"));
                calls.add(new Step("call", name, direction, limit(data.get("timeoutMs"), 1, 60000), data, List.of()));
            }
            return new Flow(limit(root.get("timeoutMs"), 1, 60000), false, List.copyOf(calls));
        }
        require(raw.size() >= 2 && raw.size() <= 256);
        Set<String> names = new HashSet<>();
        List<Step> steps = new ArrayList<>();
        for (int index = 0; index < raw.size(); index++) {
            Step step = parse(raw.get(index), registry, names, false);
            require(step.op().equals("expectCode") == (index == 0));
            require(!step.op().equals("expectClose") || index == raw.size() - 1);
            steps.add(step);
        }
        return new Flow(limit(root.get("timeoutMs"), 1, 60000), endings.equals("lfOrCrLf"), List.copyOf(steps));
    }
    private static Step parse(Object raw, Registry registry, Set<String> names, boolean nested) {
        var data = obj(raw);
        String op = str(data.get("op")), name = key(data.get("name"));
        require(names.add(name));
        int timeout = limit(data.get("timeoutMs"), 1, 60000);
        String variant = registry.variant();
        boolean udp = variant.startsWith("udp");
        if (op.equals("repeat")) {
            fields(data, "op name count timeoutMs steps");
            require(!nested);
            binding(data.get("count"), 0, 4096);
            List<?> children = list(data.get("steps"));
            require(!children.isEmpty() && children.size() <= 32);
            return new Step(op, name, "", timeout, data, children.stream().map(child -> parse(child, registry, names, true)).toList());
        }
        if (op.equals("expectClose")) {
            fields(data, "op name timeoutMs"); require(!udp && !nested);
            return new Step(op, name, "close", timeout, data, List.of());
        }
        boolean identity = op.equals("expectCode"), send = op.equals("send");
        require(send || op.equals("expect") || identity && !nested);
        fields(data, identity ? "op name type timeoutMs framing" : "op name type timeoutMs value framing compare model requestId format layout");
        String type = str(data.get("type"));
        require(switch (variant) {
            case "tcp-byte" -> type.equals("bytes");
            case "tcp-char" -> type.equals("line");
            case "tcp-data" -> identity ? type.equals("utf") : Set.of("utf", "int", "long", "float", "double").contains(type);
            case "tcp-object" -> type.equals("object");
            case "udp-text" -> type.equals("udpText");
            case "udp-object" -> type.equals(identity ? "udpText" : "udpObject");
            default -> false;
        });
        require(data.containsKey("framing") == type.equals("bytes"));
        if (type.equals("bytes")) {
            var frame = obj(data.get("framing"));
            switch (str(frame.get("mode"))) {
                case "fixedBytes" -> { fields(frame, "mode length"); binding(frame.get("length"), 1, FRAME); }
                case "delimiter" -> { fields(frame, "mode delimiter"); require(str(frame.get("delimiter")).length() <= 32 && !str(frame.get("delimiter")).isEmpty()); }
                case "eof" -> { fields(frame, "mode"); require(!identity); }
                default -> throw new IllegalArgumentException();
            }
        }
        if (!identity) {
            require(data.containsKey("value"));
            if (data.get("value") instanceof Map<?,?>) ref(data.get("value"));
            if (data.containsKey("format")) require(str(data.get("format")).length() <= 512);
            if (data.containsKey("layout")) require(Set.of("bytes", "utf", "line", "udpText").contains(type) && registry.spec().layouts().contains(key(data.get("layout"))));
            require(data.containsKey("compare") == !send);
            if (!send) validateCompare(data.get("compare"), registry);
            require(data.containsKey("model") == (type.equals("object") || type.equals("udpObject")));
            if (data.containsKey("model")) require(registry.model().getName().equals(data.get("model")));
            require(data.containsKey("requestId") == udp);
            if (udp) {
                var request = obj(data.get("requestId"));
                boolean binary = type.equals("udpObject");
                fields(request, binary ? "mode key bytes" : "mode key delimiter");
                require((send ? "capture" : "echo").equals(request.get("mode")));
                key(request.get("key"));
                require(binary ? integer(request.get("bytes")) == 8 : ";".equals(request.get("delimiter")));
            }
        }
        return new Step(op, name, type, timeout, data, List.of());
    }
    private static void validateCompare(Object compare, Registry registry) {
        if (compare instanceof String rule) { require(Set.of("exact", "trim", "int", "setUnordered").contains(rule)); return; }
        var rule = obj(compare);
        switch (str(rule.get("mode"))) {
            case "double" -> {
                fields(rule, "mode eps"); double eps = ((Number) rule.get("eps")).doubleValue();
                require(Double.isFinite(eps) && eps >= 0);
            }
            case "custom" -> { fields(rule, "mode checker"); require(registry.spec().checkers().contains(key(rule.get("checker")))); }
            default -> throw new IllegalArgumentException();
        }
    }
    static String ref(Object value) { var map = obj(value); fields(map, "ref"); return key(map.get("ref")); }
    private static void binding(Object value, int min, int max) {
        if (value instanceof Map<?,?>) ref(value); else limit(value, min, max);
    }
    static Object resolve(Object expression, Map<String,Object> values, int index) {
        Object value = expression instanceof Map<?,?> ? Objects.requireNonNull(values.get(ref(expression))) : expression;
        return value instanceof List<?> list ? list.get(index) : value;
    }
    List<Action> actions(Map<String,Object> input) {
        List<Action> actions = new ArrayList<>();
        for (Step step : steps) {
            if (!step.op().equals("repeat")) actions.add(new Action(step, -1, null));
            else {
                int count = limit(resolve(step.data().get("count"), input, -1), 0, 4096);
                for (int index = 0; index < count; index++)
                    for (Step child : step.children()) actions.add(new Action(child, index, step));
            }
        }
        return actions;
    }
    static String frameMode(Step step) { return str(obj(step.data().get("framing")).get("mode")); }
    static int frameLength(Step step, Map<String,Object> input, int index) {
        return limit(resolve(obj(step.data().get("framing")).get("length"), input, index), 1, FRAME);
    }
    static Object layout(Registry registry, Step step, Object value) {
        if (step.data().containsKey("layout")) return registry.spec().layout(str(step.data().get("layout")), str(value));
        return value;
    }
    static Object prepareCompare(Object rule, Object value) {
        String mode = rule instanceof String string ? string : str(obj(rule).get("mode"));
        return switch (mode) {
            case "int" -> new BigInteger(value.toString());
            case "trim" -> str(value).trim();
            case "double" -> {
                double number = Double.parseDouble(value.toString()); require(Double.isFinite(number)); yield number;
            }
            case "setUnordered" -> new HashSet<>((Collection<?>) value);
            default -> value;
        };
    }
    static boolean matches(Registry registry, Object rule, Object actual, Object expected) {
        if (rule instanceof Map<?,?>) {
            var map = obj(rule);
            if (map.get("mode").equals("custom")) return registry.spec().check(str(map.get("checker")), actual, expected);
            return Math.abs((Double) actual - (Double) expected) <= ((Number) map.get("eps")).doubleValue();
        }
        return Objects.deepEquals(actual, expected);
    }
}
