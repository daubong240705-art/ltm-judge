package judge;

import java.time.*;
import java.util.*;
import javax.xml.datatype.*;
import vn.medianews.EmployeeY;

final class SoapEmployeeSeniority2221 implements ProblemSpec {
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
        String[] names = {"An", "Binh", "Chi", "Dung", "Hoa", "Lan", "Minh", "Nam", "Oanh", "Phuc"};
        var list = new ArrayList<EmployeeY>();
        int n = random.nextInt(5, 13);
        LocalDate shared = LocalDate.of(2015 + random.nextInt(8), 1 + random.nextInt(12), 1 + random.nextInt(28));
        for (int i = 0; i < n; i++) {
            var e = new EmployeeY(); e.setName(names[random.nextInt(names.length)] + i);
            LocalDate d = random.nextInt(4) == 0 ? shared : LocalDate.of(2010 + random.nextInt(15), 1 + random.nextInt(12), 1 + random.nextInt(28));
            e.setStartDate(date(d)); list.add(e);
        }
        return new TestData(Map.of("input", list));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData t) {
        var out = new ArrayList<>((List<EmployeeY>) t.bindings().get("input"));
        out.sort(Comparator.comparing(e -> day(e.getStartDate())));
        return new ExpectedData(Map.of("result", out));
    }
    public Set<String> checkers() { return Set.of("result"); }
    public boolean check(String name, Object actual, Object expected) {
        return sameList(actual, expected, o -> { var e = (EmployeeY) o; return e.getName() + '|' + day(e.getStartDate()); }, true);
    }
}
