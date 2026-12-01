package judge;

import java.time.*;
import java.util.*;
import javax.xml.datatype.*;
import vn.medianews.Customer;

final class SoapPotentialCustomers2221 implements ProblemSpec {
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
        String[] places = {"Ha Noi", "Hai Phong", "Da Nang", "Hue", "Can Tho"};
        var list = new ArrayList<Customer>();
        int n = random.nextInt(6, 16);
        for (int i = 0; i < n; i++) {
            var c = new Customer(); c.setCustomerId("KH" + (100 + i)); c.setLocation(places[random.nextInt(places.length)]);
            c.setPurchaseCount(random.nextInt(1, 11));
            int cents; do cents = random.nextInt(100000, 900001); while (cents == 500000);
            c.setTotalSpent(cents / 100f); list.add(c);
        }
        list.get(0).setPurchaseCount(5); list.get(0).setTotalSpent(6200.5f);
        list.get(1).setPurchaseCount(4); list.get(1).setTotalSpent(7300.25f);
        Collections.shuffle(list, random);
        return new TestData(Map.of("input", list));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData t) {
        var out = new ArrayList<Customer>();
        for (var c : (List<Customer>) t.bindings().get("input")) if (c.getTotalSpent() > 5000 && c.getPurchaseCount() >= 5) out.add(c);
        return new ExpectedData(Map.of("result", out));
    }
    public Set<String> checkers() { return Set.of("result"); }
    public boolean check(String name, Object actual, Object expected) {
        return sameList(actual, expected, o -> { var c = (Customer) o; return c.getCustomerId() + '|' + c.getLocation() + '|' + c.getPurchaseCount() + '|' + c.getTotalSpent(); }, false);
    }
}
