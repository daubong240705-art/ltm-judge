package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2206PhuongSai implements ProblemSpec {
    public TestData generate(Random random) {
        int n = random.nextInt(4, 15);
        var numbers = random.ints(n, -40, 41).boxed().toList();
        return new TestData(Map.of("n", n, "numbers", numbers));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        var n = (Integer) input.bindings().get("n");
        var numbers = (List<Integer>) input.bindings().get("numbers");
        var result = solve(n, numbers);
        return new ExpectedData(Map.of("sum", result.sum(), "mean", result.mean(), "variance", result.variance()));
    }
    record Result(int sum, float mean, float variance) {}
    static Result solve(int n, List<Integer> numbers) {
        int sum = numbers.stream().mapToInt(Integer::intValue).sum();
        double mean = (double) sum / n;
        double squared = 0;
        for (int number : numbers) squared += (number - mean) * (number - mean);
        return new Result(sum, (float) mean, (float) (squared / n));
    }
}
