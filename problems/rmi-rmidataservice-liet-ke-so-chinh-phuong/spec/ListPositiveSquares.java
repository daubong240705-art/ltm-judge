package judge;

import java.util.*;

final class ListPositiveSquares implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("input", random.nextInt(1, 2500)));
    }

    @Override public ExpectedData expected(TestData test) {
        Object input = test.bindings().get("input");
        var result = new ArrayList<Integer>();
        int limit = (Integer) input;
        for (int number = 1; number < limit; number++) {
            int root = (int) Math.sqrt(number);
            if (root * root == number) result.add(number);
        }
        return new ExpectedData(Map.of("result", result));
    }
}
