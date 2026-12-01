package judge;

import java.time.*;
import java.util.*;
import javax.xml.datatype.*;
import vn.medianews.CustomerY;

final class SoapInactiveCustomers implements ProblemSpec {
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
        var list = new ArrayList<CustomerY>();
        int n = random.nextInt(6, 15);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        for (int i = 0; i < n; i++) {
            var c = new CustomerY(); c.setCustomerId("KH" + (100 + i));
            int ago = random.nextBoolean() ? random.nextInt(5, 151) : random.nextInt(215, 800);
            c.setLastTransactionDate(date(today.minusDays(ago))); list.add(c);
        }
        list.get(0).setLastTransactionDate(date(today.minusDays(30))); list.get(1).setLastTransactionDate(date(today.minusDays(400)));
        Collections.shuffle(list, random);
        return new TestData(Map.of("input", list));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData t) {
        LocalDate limit = LocalDate.now(ZoneOffset.UTC).minusMonths(6);
        var out = new ArrayList<CustomerY>();
        for (var c : (List<CustomerY>) t.bindings().get("input")) if (day(c.getLastTransactionDate()).isBefore(limit)) out.add(c);
        return new ExpectedData(Map.of("result", out));
    }
    public Set<String> checkers() { return Set.of("result"); }
    public boolean check(String name, Object actual, Object expected) {
        return sameList(actual, expected, o -> { var c = (CustomerY) o; return c.getCustomerId() + '|' + day(c.getLastTransactionDate()); }, true);
    }
}
