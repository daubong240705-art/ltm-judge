package judge;

import java.time.*;
import java.util.*;
import javax.xml.datatype.*;
import vn.medianews.Order;

final class SoapTopCustomerOrders implements ProblemSpec {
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
        String[] statuses = {"completed", "pending", "canceled"};
        List<Order> list;
        do {
            list = new ArrayList<>();
            int n = random.nextInt(6, 15);
            for (int i = 0; i < n; i++) {
                var o = new Order(); o.setCustomerId("KH" + random.nextInt(1, 5));
                o.setAmount(random.nextInt(1000, 100001) / 100f); o.setStatus(statuses[random.nextInt(statuses.length)]);
                list.add(o);
            }
        } while (top(list) == null || !tricky(list));
        return new TestData(Map.of("input", list));
    }
    static boolean tricky(List<Order> list) {
        String best = top(list);
        long count = list.stream().filter(o -> o.getCustomerId().equals(best)).count();
        Order max = Collections.max(list, Comparator.comparing(Order::getAmount));
        return count >= 2 && !max.getCustomerId().equals(best);
    }
    static String top(List<Order> list) {
        var total = new TreeMap<String, Double>();
        for (var o : list) total.merge(o.getCustomerId(), (double) o.getAmount(), Double::sum);
        double best = Collections.max(total.values());
        var winners = total.entrySet().stream().filter(e -> Math.abs(e.getValue() - best) < 0.5).toList();
        return winners.size() == 1 ? winners.get(0).getKey() : null;
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData t) {
        var list = (List<Order>) t.bindings().get("input");
        String best = top(list);
        var out = new ArrayList<Order>();
        for (var o : list) if (o.getCustomerId().equals(best)) out.add(o);
        return new ExpectedData(Map.of("result", out));
    }
    public Set<String> checkers() { return Set.of("result"); }
    public boolean check(String name, Object actual, Object expected) {
        return sameList(actual, expected, o -> { var x = (Order) o; return x.getCustomerId() + '|' + x.getAmount() + '|' + x.getStatus(); }, true);
    }
}
