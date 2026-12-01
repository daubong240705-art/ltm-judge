package judge;

import java.util.*;

final class ListPrimes implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("input", random.nextInt(1, 300)));
    }

    @Override public ExpectedData expected(TestData test) {
        Object input = test.bindings().get("input");
        var result = new ArrayList<Integer>();
        int limit = (Integer) input;
        boolean[] composite = new boolean[limit + 1];
        for (int number = 2; number <= limit; number++) {
            if (composite[number]) continue;
            result.add(number);
            for (int multiple = number * number; multiple <= limit; multiple += number) composite[multiple] = true;
        }
        return new ExpectedData(Map.of("result", result));
    }
}
