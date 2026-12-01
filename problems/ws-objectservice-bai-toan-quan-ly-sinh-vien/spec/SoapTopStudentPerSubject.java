package judge;

import java.time.*;
import java.util.*;
import javax.xml.datatype.*;
import vn.medianews.StudentY;

final class SoapTopStudentPerSubject implements ProblemSpec {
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
        String[] subjects = {"Java", "Mang", "CSDL", "Web"};
        String[] names = {"An", "Binh", "Chi", "Dung", "Hoa", "Lan", "Minh", "Nam", "Oanh", "Phuc"};
        List<StudentY> list;
        do {
            list = new ArrayList<>();
            int n = random.nextInt(6, 16);
            for (int i = 0; i < n; i++) {
                var s = new StudentY();
                s.setStudentId("SV" + (100 + i)); s.setName(names[random.nextInt(names.length)]);
                s.setSubject(subjects[random.nextInt(subjects.length)]); s.setScore(random.nextInt(0, 41) / 4f);
                list.add(s);
            }
        } while (!uniqueMax(list));
        return new TestData(Map.of("input", list));
    }
    static boolean uniqueMax(List<StudentY> list) {
        var max = new HashMap<String, Float>(); var count = new HashMap<String, Integer>();
        for (var s : list) max.merge(s.getSubject(), s.getScore(), Math::max);
        for (var s : list) if (s.getScore() == max.get(s.getSubject())) count.merge(s.getSubject(), 1, Integer::sum);
        return count.values().stream().allMatch(c -> c == 1);
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData t) {
        var list = (List<StudentY>) t.bindings().get("input");
        var max = new HashMap<String, Float>();
        for (var s : list) max.merge(s.getSubject(), s.getScore(), Math::max);
        var out = new ArrayList<StudentY>();
        for (var s : list) if (s.getScore() == max.get(s.getSubject())) out.add(s);
        return new ExpectedData(Map.of("result", out));
    }
    public Set<String> checkers() { return Set.of("result"); }
    public boolean check(String name, Object actual, Object expected) {
        return sameList(actual, expected, o -> { var s = (StudentY) o; return s.getStudentId() + '|' + s.getName() + '|' + s.getSubject() + '|' + s.getScore(); }, true);
    }
}
