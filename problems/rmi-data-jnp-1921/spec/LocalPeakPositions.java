package judge;

import java.util.*;

final class LocalPeakPositions implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("input", random.ints(random.nextInt(2, 21), -8, 9).toArray()));
    }

    @Override public ExpectedData expected(TestData test) {
        Object input = test.bindings().get("input");
        var result = new ArrayList<Integer>();
        int[] values = (int[]) input;
        for (int index = 0; index < values.length; index++) {
            if ((index == 0 || values[index] > values[index - 1]) &&
                    (index == values.length - 1 || values[index] > values[index + 1])) result.add(index + 1);
        }
        return new ExpectedData(Map.of("result", result));
    }
}
