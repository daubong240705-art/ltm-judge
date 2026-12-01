package samples;

import judge.ProblemSpec;
import TCP.Laptop;
import java.util.*;

public final class ExternalLaptopRestore implements ProblemSpec {
    static final String[] FIRST = {"lenovo", "dell", "asus", "acer", "hp", "msi"};
    static final String[] MIDDLE = {"thinkpad", "vostro", "zenbook", "aspire", "pavilion", "katana", "ideapad", "latitude"};
    static final String[] LAST = {"T520", "X1", "G15", "5410", "A7", "S14", "E14", "Pro"};
    public TestData generate(Random random) {
        var words = new ArrayList<String>();
        words.add(FIRST[random.nextInt(FIRST.length)]);
        int m1 = random.nextInt(MIDDLE.length), m2;
        do m2 = random.nextInt(MIDDLE.length); while (m2 == m1);
        words.add(MIDDLE[m1]); words.add(MIDDLE[m2]);
        words.add(LAST[random.nextInt(LAST.length)]);
        String original = String.join(" ", words);
        var quantity = new StringBuilder();
        for (int i = random.nextInt(3, 5); i > 0; i--) quantity.append(random.nextInt(1, 10));
        String code = "LT" + random.nextInt(100, 1000);
        var shown = new Laptop(random.nextInt(1000, 10000), code, swap(original), Integer.parseInt(quantity.reverse().toString()));
        return new TestData(Map.of("input", shown));
    }
    static String swap(String name) {
        String[] w = name.trim().split("\\s+");
        String t = w[0]; w[0] = w[w.length - 1]; w[w.length - 1] = t;
        return String.join(" ", w);
    }
    public ExpectedData expected(TestData test) {
        var v = (Laptop) test.bindings().get("input");
        int quantity = Integer.parseInt(new StringBuilder(Integer.toString(v.quantity)).reverse().toString());
        return new ExpectedData(Map.of("result", new Laptop(v.id, v.code, swap(v.name), quantity)));
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Laptop a && expected instanceof Laptop e && a.id == e.id && Objects.equals(a.code, e.code)
            && Objects.equals(a.name, e.name) && a.quantity == e.quantity;
    }
}
