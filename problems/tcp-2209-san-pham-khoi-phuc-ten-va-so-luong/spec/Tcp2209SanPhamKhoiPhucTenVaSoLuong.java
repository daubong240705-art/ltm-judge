package samples;

import judge.ProblemSpec;
import TCP.Product917;
import java.util.*;

public final class Tcp2209SanPhamKhoiPhucTenVaSoLuong implements ProblemSpec {
    public TestData generate(Random random) {
        return new TestData(Map.of("input", new Product917(random.nextInt(1, 900), "SP917", "T520 thinkpad lenovo", 1000 + 10 * random.nextInt(1, 25) + 9)));
    }
    public ExpectedData expected(TestData test) {
        return new ExpectedData(Map.of("result", solve((Product917) test.bindings().get("input"))));
    }
    static Product917 solve(Product917 value) {
        String[] words = value.name.strip().split("\\s+");
        String first = words[0];
        words[0] = words[words.length - 1];
        words[words.length - 1] = first;
        int quantity = Integer.parseInt(new StringBuilder(Integer.toString(value.quantity)).reverse().toString());
        return new Product917(value.id, value.code, String.join(" ", words), quantity);
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Product917 left && expected instanceof Product917 right && Objects.equals(left.id, right.id) && Objects.equals(left.code, right.code) && Objects.equals(left.name, right.name) && Objects.equals(left.quantity, right.quantity);
    }
}
