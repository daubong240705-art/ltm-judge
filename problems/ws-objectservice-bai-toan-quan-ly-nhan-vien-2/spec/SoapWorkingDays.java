package judge;

import java.time.*;
import java.util.*;
import javax.xml.datatype.*;
import vn.medianews.Employee;

final class SoapWorkingDays implements ProblemSpec {
    static XMLGregorianCalendar date(LocalDate d) {
        try { return DatatypeFactory.newInstance().newXMLGregorianCalendar(d.getYear(), d.getMonthValue(), d.getDayOfMonth(), 12, 0, 0, 0, 0); }
        catch (DatatypeConfigurationException e) { throw new IllegalStateException(e); }
    }
    static LocalDate day(XMLGregorianCalendar c) { return c == null ? null : LocalDate.of(c.getYear(), c.getMonth(), c.getDay()); }
    static boolean sameList(Object actual, Object expected, java.util.function.Function<Object, String> key, boolean ordered) {
        if (!(actual instanceof List<?> a) || !(expected instanceof List<?> e) || a.size() != e.size()) return false;
        var left = new ArrayList<String>(); var right = new ArrayList<String>();
        for (Object o : a) left.add(key.apply(o));
        for (Object o : e) right.add(key.apply(o));
        if (!ordered) { Collections.sort(left); Collections.sort(right); }
        return left.equals(right);
    }
    public TestData generate(Random random) {
        LocalDate start = LocalDate.of(2020 + random.nextInt(6), 1 + random.nextInt(12), 1 + random.nextInt(28));
        var e = new Employee(); e.setStartDate(date(start)); e.setEndDate(date(start.plusDays(random.nextInt(7, 60))));
        return new TestData(Map.of("input", e));
    }
    public ExpectedData expected(TestData t) {
        var in = (Employee) t.bindings().get("input");
        int days = 0;
        for (LocalDate d = day(in.getStartDate()); !d.isAfter(day(in.getEndDate())); d = d.plusDays(1))
            if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) days++;
        var out = new Employee(); out.setStartDate(in.getStartDate()); out.setEndDate(in.getEndDate()); out.setWorkingDays(days);
        return new ExpectedData(Map.of("result", out));
    }
    public Set<String> checkers() { return Set.of("result"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Employee a && expected instanceof Employee e && Objects.equals(day(a.getStartDate()), day(e.getStartDate()))
            && Objects.equals(day(a.getEndDate()), day(e.getEndDate())) && a.getWorkingDays() == e.getWorkingDays();
    }
}
