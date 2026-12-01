package samples;

import judge.ProblemSpec;
import TCP.Product;
import java.util.*;

public final class ExternalProductVatFee implements ProblemSpec {
    public TestData generate(Random random) {
        String name = "product-" + Long.toString(random.nextLong(46656, 1679616), 36).toUpperCase();
        double price = random.nextInt(30000, 160001) / 100.0;
        return new TestData(Map.of("input", new Product(random.nextInt(1000, 10000), random.nextInt(0, 41), price, name)));
    }
    public ExpectedData expected(TestData test) {
        var v = (Product) test.bindings().get("input");
        double fee = v.price >= 800 ? 15 : 0;
        double price = Math.round((v.price * (100 - v.discount) / 100.0 * 1.08 + fee) * 100) / 100.0;
        return new ExpectedData(Map.of("result", new Product(v.id, v.discount, price, v.name)));
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Product a && expected instanceof Product e && a.id == e.id && a.discount == e.discount
            && Objects.equals(a.name, e.name) && Math.abs(a.price - e.price) <= 0.005 + 1e-9;
    }
}
