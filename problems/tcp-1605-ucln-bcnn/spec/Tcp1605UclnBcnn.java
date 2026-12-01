package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp1605UclnBcnn implements ProblemSpec {
    public TestData generate(Random random) {
        int factor = random.nextInt(2, 26);
        int a = factor * 5, b = factor * 7;
        return new TestData(Map.of("a", a, "b", b));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        var a = (Integer) input.bindings().get("a");
        var b = (Integer) input.bindings().get("b");
        var result = solve(a, b);
        return new ExpectedData(Map.of("gcd", result.gcd(), "lcm", result.lcm()));
    }
    record Result(int gcd, int lcm) {}
    static Result solve(int a, int b) {
        int left = a, right = b;
        while (right != 0) {
            int remainder = left % right;
            left = right;
            right = remainder;
        }
        return new Result(left, a / left * b);
    }
}
