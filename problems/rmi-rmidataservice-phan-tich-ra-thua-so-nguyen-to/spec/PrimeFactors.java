package judge;

import java.util.*;

final class PrimeFactors implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("input", random.nextInt(1, 20001)));
    }

    @Override public ExpectedData expected(TestData test) {
        Object input = test.bindings().get("input");
        var result = new ArrayList<Integer>();
        int remaining = (Integer) input;
        for (int factor = 2; factor <= remaining; factor++) {
            while (remaining % factor == 0) { result.add(factor); remaining /= factor; }
        }
        return new ExpectedData(Map.of("result", result));
    }
}
