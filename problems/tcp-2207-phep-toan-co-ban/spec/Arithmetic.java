package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Arithmetic implements ProblemSpec {
    public TestData generate(Random random) {
        int divisor = random.nextInt(2, 18);
        return new TestData(Map.of("a", divisor * random.nextInt(16, 65), "b", divisor * random.nextInt(66, 95)));
    }
    public ExpectedData expected(TestData input) {
        int first = (int) input.bindings().get("a"), second = (int) input.bindings().get("b");
        int gcd = java.math.BigInteger.valueOf(first).gcd(java.math.BigInteger.valueOf(second)).intValueExact();
        return new ExpectedData(Map.of("gcd", gcd, "lcm", first * second / gcd, "sum", first + second, "product", first * second));
    }
}
