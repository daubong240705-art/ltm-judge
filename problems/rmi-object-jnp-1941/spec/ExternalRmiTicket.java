package judge;

import java.util.*;
import RMI.*;

final class ExternalRmiTicket implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String priority = List.of("CRITICAL", "HIGH", "MEDIUM", "LOW").get(random.nextInt(4));
        var input = new TicketSla(Long.toUnsignedString(random.nextLong(), 36), priority, random.nextInt(1, 140));
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        TicketSla input = (TicketSla) test.bindings().get("input");
        int age = input.getOpenedHoursAgo();
        int limit = Map.of("CRITICAL", 2, "HIGH", 8, "MEDIUM", 24, "LOW", 72).get(input.getPriority());
        boolean breached = age > limit;
        var result = new TicketSla(input.getTicketId(), input.getPriority(), age);
        result.setBreached(breached);
        result.setAction(!breached ? "MONITOR" : limit == 2 || age > 96 ? "ESCALATE_L2" : "ESCALATE_L1");
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() { return Set.of("ticket"); }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof TicketSla submitted)) return false;
        var wanted = (TicketSla) expected;
        return Objects.equals(wanted.getTicketId(), submitted.getTicketId())
                && Objects.equals(wanted.getPriority(), submitted.getPriority())
                && wanted.getOpenedHoursAgo() == submitted.getOpenedHoursAgo()
                && wanted.isBreached() == submitted.isBreached()
                && Objects.equals(wanted.getAction(), submitted.getAction());
    }
}
