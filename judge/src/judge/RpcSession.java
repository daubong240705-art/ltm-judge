package judge;

import java.net.*;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static judge.Flow.*;
import static judge.Json.*;
import static judge.Submission.elapsed;

final class RpcSession {
    static final String EXAM_IP = "203.162.10.109";
    record Call(Flow.Step step, Object value, Object comparison) {}
    record Plan(boolean hidden, String student, String code, List<Call> calls) {}
    interface Server extends AutoCloseable { @Override void close(); }
    interface Dispatch {
        Object invoke(String service, String method, String student, String code, Object value);
        default void submit(String service, String method, String student, String code, Object value) {
            invoke(service, method, student, code, value);
        }
    }

    static boolean applies(Registry registry) {
        return registry.variant().startsWith("rmi-") || registry.variant().startsWith("ws-");
    }

    static void validate(Registry registry, String service, String method, String direction) {
        boolean request = direction.equals("request");
        boolean soap = registry.variant().startsWith("ws-");
        Class<?> contract = soap ? SoapServer.contract(service) : RmiServer.contract(service);
        Class<?> configured = soap ? SoapServer.forVariant(registry.variant()) : RmiServer.forVariant(registry.variant());
        require(contract == configured);
        require(Arrays.stream(contract.getMethods()).anyMatch(candidate -> candidate.getName().equals(method)
                && candidate.getParameterCount() == (request ? 2 : 3)
                && (candidate.getReturnType() != void.class) == request));
    }

    static Plan plan(Flow flow, Map<String,Object> input, Map<String,Object> expected, String student, String code, boolean hidden) {
        return new Plan(hidden, student, code, flow.steps().stream().map(step -> {
            boolean request = step.type().equals("request");
            Object value = Objects.requireNonNull((request ? input : expected).get(ref(step.data().get("value"))));
            return new Call(step, value, request ? null : prepareCompare(step.data().get("compare"), value));
        }).toList());
    }

    private final Registry registry;
    private final Plan plan;
    private final List<Object> events = new ArrayList<>();
    private int position;
    private long start, stepStart;
    private String failure;
    private boolean truncated;

    private RpcSession(Registry registry, Plan plan) { this.registry = registry; this.plan = plan; }

    void submit(String service, String method, String student, String code, Object value) {
        try { invoke(service, method, student, code, value); }
        catch (IllegalArgumentException ignored) { }
    }

    synchronized Object invoke(String service, String method, String student, String code, Object value) {
        Call call = position < plan.calls().size() ? plan.calls().get(position) : null;
        boolean identity = plan.student().equals(student) && plan.code().equals(code);
        String status;
        if (failure != null) status = failure;
        else if (!service.equals(plan.calls().getFirst().step().data().get("service"))) status = "RPC_SERVICE";
        else if (!identity) status = "IDENTITY";
        else if (call == null) status = "RPC_EXTRA";
        else if (elapsed(stepStart) >= call.step().timeout()) status = "RPC_MISSING";
        else if (!method.equals(call.step().data().get("method"))) status = "RPC_ORDER";
        else if (call.step().type().equals("submit")) {
            Object rule = call.step().data().get("compare");
            try {
                status = matches(registry, rule, prepareCompare(rule, value), call.comparison()) ? "OK" : "VALUE";
            } catch (IllegalArgumentException | ClassCastException | NullPointerException error) { status = "VALUE"; }
        } else status = "OK";
        if (!plan.hidden()) {
            if (events.size() < 128) events.add(map("seq", events.size() + 1, "elapsedMs", elapsed(start),
                    "step", service + "." + method, "direction", "C->S", "type", "call",
                    "status", status.equals("OK") ? "ok" : "error", "diagnosticCode", status,
                    "valuePreview", identity ? "Định danh đúng" : "Định danh không khớp"));
            else truncated = true;
        }
        if (!status.equals("OK")) {
            failure = status;
            throw new IllegalArgumentException("Lời gọi không hợp lệ hoặc giá trị nộp không khớp.");
        }
        position++;
        stepStart = System.nanoTime();
        return call.step().type().equals("request") ? call.value() : null;
    }

    static Map<String,Object> run(Registry registry, Flow flow, Plan plan, Session.Limits limits, InetAddress bind,
                                  Path classes, Path cwd, String main, int ordinal, boolean sandbox) throws Exception {
        boolean soap = registry.variant().startsWith("ws-");
        var session = new RpcSession(registry, plan);
        Server server = soap ? SoapServer.open(bind, registry.port(), session, str(plan.calls().getFirst().step().data().get("service")))
                : RmiServer.open(bind, registry, session);
        try (server) {
            session.start = session.stepStart = System.nanoTime();
            var command = sandbox
                    ? new ArrayList<>(List.of("/usr/bin/python3", "-I", "/opt/judge/launcher.py", "client", classes.toString(), Integer.toString(limits.heapMb()), main))
                    : new ArrayList<>(List.of(Submission.jdk("java"), "-Xmx" + limits.heapMb() + "m", "-Dfile.encoding=UTF-8",
                            "-classpath", soap ? Submission.soapClasspath(classes) : classes.toString(), main));
            if (soap && sandbox) command.add("soap");
            try (var child = new Submission.Child(command, cwd)) {
                boolean done = child.process.waitFor(Math.min(flow.timeout(), limits.sessionMs()), TimeUnit.MILLISECONDS);
                child.stop();
                synchronized (session) {
                    String diagnostic = session.failure;
                    if (diagnostic == null) {
                        var logs = new HashMap<String,Object>();
                        child.stderr.copyTo(logs, "stderr", "");
                        String stderr = str(logs.get("stderr"));
                        if (done && child.process.exitValue() != 0 && !soap) diagnostic = rmiDiagnostic(stderr);
                        if (diagnostic == null) diagnostic = !done ? "DEADLINE" : child.process.exitValue() != 0 ? "CLIENT_EXIT"
                                : session.position == plan.calls().size() ? "OK" : "RPC_MISSING";
                    }
                    String verdict = switch (diagnostic) {
                        case "OK" -> "AC";
                        case "VALUE" -> "WA";
                        case "CLIENT_EXIT" -> "RE";
                        case "DEADLINE" -> "TLE";
                        default -> "Protocol Error";
                    };
                    long duration = elapsed(session.start);
                    var result = map("ordinal", ordinal, "visibility", plan.hidden() ? "hidden" : "public", "verdict", verdict,
                            "elapsedMs", plan.hidden() ? (duration + 50) / 100 * 100 : duration,
                            "diagnosticCode", plan.hidden() && !verdict.equals("AC") ? "TEST_FAILED" : diagnostic);
                    if (!plan.hidden()) {
                        child.logs(result, "");
                        for (String channel : List.of("stdout", "stderr")) {
                            String text = str(result.get(channel)).replace(plan.student() + ";" + plan.code(), "<định danh>");
                            result.put(channel, text);
                        }
                        result.put("events", session.events);
                        result.put("eventsTruncated", session.truncated);
                    }
                    return result;
                }
            }
        }
    }

    private static String rmiDiagnostic(String stderr) {
        if (stderr.contains("java.rmi.NotBoundException")) return "RPC_SERVICE";
        if (stderr.contains("java.io.InvalidClassException") && stderr.contains("serialVersionUID")) return "RMI_UID";
        if (stderr.contains("java.lang.ClassNotFoundException: RMI.") || stderr.contains("java.lang.ClassCastException:") && stderr.contains("RMI.")) return "RMI_PACKAGE";
        if (stderr.contains("unrecognized method hash")) return "RMI_SIGNATURE";
        return null;
    }
}
