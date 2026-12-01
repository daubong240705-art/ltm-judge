package judge;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import RMI.Ticket;

final class RmiTicketSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String id = "T" + random.nextInt(10000);
        return new TestData(Map.of("input", new Ticket(id, List.of("Charity Concert", "Network Day", "spring Festival").get(random.nextInt(3)), LocalDate.of(2014 + random.nextInt(13), random.nextInt(1, 13), random.nextInt(1, 29)).format(DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT)))));
    }

    @Override public ExpectedData expected(TestData data) {
        var input = (Ticket) data.bindings().get("input");
        var result = new Ticket(input.getId(), input.getEventName(), input.getSaleDate());
        String name = input.getEventName().toUpperCase(Locale.ROOT);
        String date = input.getSaleDate();
        String absent = "0123456789".replaceAll("[" + date.replace("/", "") + "]", "");
        String monthDay = LocalDate.parse(date, DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT))
                .format(DateTimeFormatter.ofPattern("MMdd", Locale.ROOT));
        result.setTicketCode(String.format(Locale.ROOT, "%c%c%s%c%c", name.charAt(0), name.charAt(name.length() - 1),
                monthDay, absent.charAt(absent.length() - 1), absent.charAt(0)));
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() { return Set.of("object"); }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof Ticket submitted)) return false;
        var wanted = (Ticket) expected;
        return Objects.equals(submitted.getId(), wanted.getId())
                && Objects.equals(submitted.getEventName(), wanted.getEventName())
                && Objects.equals(submitted.getSaleDate(), wanted.getSaleDate())
                && Objects.equals(submitted.getTicketCode(), wanted.getTicketCode());
    }
}
