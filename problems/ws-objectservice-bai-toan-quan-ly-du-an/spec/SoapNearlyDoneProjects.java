package judge;

import java.time.*;
import java.util.*;
import javax.xml.datatype.*;
import vn.medianews.Project;

final class SoapNearlyDoneProjects implements ProblemSpec {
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
        String[] names = {"Portal", "Mobile", "Billing", "Search", "Report", "Chat", "Store", "Mail"};
        var list = new ArrayList<Project>();
        int n = random.nextInt(6, 15);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        for (int i = 0; i < n; i++) {
            var p = new Project(); p.setProjectId("DA" + (100 + i)); p.setProjectName(names[random.nextInt(names.length)] + " " + i);
            p.setCompletionPercentage(random.nextInt(80, 201) / 2f);
            int ahead = random.nextBoolean() ? random.nextInt(1, 11) : random.nextInt(25, 120);
            p.setDueDate(date(today.plusDays(ahead))); list.add(p);
        }
        list.get(0).setCompletionPercentage(90f); list.get(0).setDueDate(date(today.plusDays(5)));
        list.get(1).setCompletionPercentage(95f); list.get(1).setDueDate(date(today.plusDays(40)));
        Collections.shuffle(list, random);
        return new TestData(Map.of("input", list));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData t) {
        LocalDate limit = LocalDate.now(ZoneOffset.UTC).plusDays(15);
        var out = new ArrayList<Project>();
        for (var p : (List<Project>) t.bindings().get("input"))
            if (p.getCompletionPercentage() >= 80 && !day(p.getDueDate()).isAfter(limit)) out.add(p);
        return new ExpectedData(Map.of("result", out));
    }
    public Set<String> checkers() { return Set.of("result"); }
    public boolean check(String name, Object actual, Object expected) {
        return sameList(actual, expected, o -> { var p = (Project) o; return p.getProjectId() + '|' + p.getProjectName() + '|' + p.getCompletionPercentage() + '|' + day(p.getDueDate()); }, true);
    }
}
