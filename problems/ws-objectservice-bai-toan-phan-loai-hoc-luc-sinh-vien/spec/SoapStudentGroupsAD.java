package judge;

import java.time.*;
import java.util.*;
import javax.xml.datatype.*;
import vn.medianews.Student;

final class SoapStudentGroupsAD implements ProblemSpec {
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
        String[] names = {"An", "Binh", "Chi", "Dung", "Hoa", "Lan", "Minh", "Nam", "Oanh", "Phuc", "Quan", "Son"};
        var list = new ArrayList<Student>();
        int n = random.nextInt(6, 16);
        for (int i = 0; i < n; i++) {
            int tenth;
            do tenth = random.nextInt(20, 101); while (tenth == 80 || tenth == 65 || tenth == 50);
            var s = new Student(); s.setName(names[random.nextInt(names.length)] + i); s.setScore(tenth / 10f);
            list.add(s);
        }
        list.get(0).setScore(7.2f); list.get(1).setScore(3.4f);
        Collections.shuffle(list, random);
        return new TestData(Map.of("input", list));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData t) {
        var out = new ArrayList<Student>();
        for (var s : (List<Student>) t.bindings().get("input")) if (s.getScore() >= 8.0 || s.getScore() < 5.0) out.add(s);
        return new ExpectedData(Map.of("result", out));
    }
    public Set<String> checkers() { return Set.of("result"); }
    public boolean check(String name, Object actual, Object expected) {
        return sameList(actual, expected, o -> { var s = (Student) o; return s.getName() + '|' + s.getScore(); }, false);
    }
}
