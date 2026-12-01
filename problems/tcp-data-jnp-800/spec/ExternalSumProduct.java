package judge;

import java.util.*;

final class ExternalSumProduct implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("first", random.nextInt(-50, 51), "second", random.nextInt(2, 60)));
    }

    @Override public ExpectedData expected(TestData test) {
        int first = (Integer) test.bindings().get("first"), second = (Integer) test.bindings().get("second");
        return new ExpectedData(Map.of("sum", Integer.sum(first, second), "product", Math.multiplyExact(first, second)));
    }
}
