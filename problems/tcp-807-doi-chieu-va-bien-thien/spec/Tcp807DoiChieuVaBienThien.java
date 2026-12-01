package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp807DoiChieuVaBienThien implements ProblemSpec {
    public TestData generate(Random random) {
        int offset = random.nextInt(-30, 30);
        String numbers = offset + "," + (offset + 4) + "," + (offset + 4) + "," + (offset + 3) + "," + (offset + 8);
        return new TestData(Map.of("numbers", numbers));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        var numbers = (String) input.bindings().get("numbers");
        var result = solve(numbers);
        return new ExpectedData(Map.of("turns", result.turns(), "variation", result.variation()));
    }
    record Result(int turns, int variation) {}
    static Result solve(String numbers) {
        int[] values = Arrays.stream(numbers.split(",")).mapToInt(Integer::parseInt).toArray();
        int previous = 0, turns = 0, variation = 0;
        for (int index = 1; index < values.length; index++) {
            int delta = values[index] - values[index - 1];
            int direction = Integer.signum(delta);
            if (direction == 0) continue;
            if (previous != 0 && previous != direction) turns++;
            previous = direction;
            variation += Math.abs(delta);
        }
        return new Result(turns, variation);
    }
}
