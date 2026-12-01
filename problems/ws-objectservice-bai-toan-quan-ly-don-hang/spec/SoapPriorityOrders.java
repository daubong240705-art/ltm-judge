package judge;

import java.time.*;
import java.util.*;
import javax.xml.datatype.*;
import vn.medianews.OrderY;

final class SoapPriorityOrders implements ProblemSpec {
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
        String[] statuses = {"pending", "processing", "completed"};
        var list = new ArrayList<OrderY>();
        int n = random.nextInt(6, 15);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        for (int i = 0; i < n; i++) {
            var o = new OrderY(); o.setOrderId("DH" + (1000 + i)); o.setCustomerId("KH" + random.nextInt(10, 30));
            o.setStatus(statuses[random.nextInt(statuses.length)]);
            int ago = random.nextBoolean() ? random.nextInt(0, 21) : random.nextInt(40, 200);
            o.setOrderDate(date(today.minusDays(ago))); list.add(o);
        }
        list.get(0).setStatus("pending"); list.get(0).setOrderDate(date(today.minusDays(3)));
        list.get(1).setStatus("processing"); list.get(1).setOrderDate(date(today.minusDays(90)));
        Collections.shuffle(list, random);
        return new TestData(Map.of("input", list));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData t) {
        LocalDate limit = LocalDate.now(ZoneOffset.UTC).minusDays(30);
        var out = new ArrayList<OrderY>();
        for (var o : (List<OrderY>) t.bindings().get("input"))
            if ((o.getStatus().equals("pending") || o.getStatus().equals("processing")) && !day(o.getOrderDate()).isBefore(limit)) out.add(o);
        return new ExpectedData(Map.of("result", out));
    }
    public Set<String> checkers() { return Set.of("result"); }
    public boolean check(String name, Object actual, Object expected) {
        return sameList(actual, expected, o -> { var x = (OrderY) o; return x.getOrderId() + '|' + x.getStatus() + '|' + x.getCustomerId() + '|' + day(x.getOrderDate()); }, true);
    }
}
