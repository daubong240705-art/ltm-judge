package judge;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import RMI.Event;

final class RmiEventSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String id = "E" + random.nextInt(10000);
        return new TestData(Map.of("input", new Event(id, List.of("Charity Run", "Network Day", "spring Festival").get(random.nextInt(3)), LocalDate.of(2024, random.nextInt(1, 13), random.nextInt(1, 29)).toString(), new int[]{125, 499, 500, 999, 1000, 1200}[random.nextInt(6)])));
    }

    @Override public ExpectedData expected(TestData data) {
        var input = (Event) data.bindings().get("input");
        var result = new Event(input.getId(), input.getEventName(), input.getEventDate(), input.getExpectedAttendance());
        int attendance = input.getExpectedAttendance();
        String prefix = attendance < 500 ? "S" : attendance < 1000 ? "M" : "L";
        String name = input.getEventName().strip().toUpperCase(Locale.ROOT);
        result.setEventCode(prefix + name.charAt(0) + name.charAt(name.length() - 1)
                + LocalDate.parse(input.getEventDate()).format(DateTimeFormatter.ofPattern("ddMM", Locale.ROOT)));
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() { return Set.of("object"); }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof Event submitted)) return false;
        var wanted = (Event) expected;
        return Objects.equals(submitted.getId(), wanted.getId())
                && Objects.equals(submitted.getEventName(), wanted.getEventName())
                && Objects.equals(submitted.getEventDate(), wanted.getEventDate())
                && Objects.equals(submitted.getEventCode(), wanted.getEventCode())
                && submitted.getExpectedAttendance() == wanted.getExpectedAttendance();
    }
}
