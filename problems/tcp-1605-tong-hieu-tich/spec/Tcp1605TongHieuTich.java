package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp1605TongHieuTich implements ProblemSpec {
    public TestData generate(Random random) {
        int a = random.nextInt(3, 45), b = random.nextInt(46, 81);
        return new TestData(Map.of("a", a, "b", b));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        var a = (Integer) input.bindings().get("a");
        var b = (Integer) input.bindings().get("b");
        var result = solve(a, b);
        return new ExpectedData(Map.of("sum", result.sum(), "difference", result.difference(), "product", result.product()));
    }
    record Result(int sum, int difference, int product) {}
    static Result solve(int a, int b) {
        return new Result(a + b, a - b, a * b);
    }
}
