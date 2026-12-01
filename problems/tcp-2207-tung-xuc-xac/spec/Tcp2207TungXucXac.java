package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2207TungXucXac implements ProblemSpec {
    public TestData generate(Random random) {
        int n = random.nextInt(9, 35);
        var rolls = random.ints(n, 1, 5).boxed().toList();
        return new TestData(Map.of("n", n, "rolls", rolls));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        var n = (Integer) input.bindings().get("n");
        var rolls = (List<Integer>) input.bindings().get("rolls");
        var result = solve(n, rolls);
        return new ExpectedData(Map.of("probabilities", result.probabilities()));
    }
    record Result(List<Float> probabilities) {}
    static Result solve(int n, List<Integer> rolls) {
        int[] frequency = new int[6];
        for (int roll : rolls) frequency[roll - 1]++;
        var probabilities = new ArrayList<Float>();
        for (int count : frequency) probabilities.add((float) count / n);
        return new Result(probabilities);
    }
}
