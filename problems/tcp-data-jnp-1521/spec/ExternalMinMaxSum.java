package samples;

import judge.ProblemSpec;
import java.util.*;

public final class ExternalMinMaxSum implements ProblemSpec {
    public TestData generate(Random random) {
        int n = random.nextInt(5, 21);
        var values = new ArrayList<Integer>();
        for (int i = 0; i < n; i++) values.add(random.nextInt(-500, 501));
        return new TestData(Map.of("n", n, "values", values));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((List<Integer>) input.bindings().get("values"))));
    }
    static String solve(List<Integer> values) {
        int min = Collections.min(values), max = Collections.max(values);
        long sum = 0; for (int v : values) sum += v;
        return min + ";" + max + ";" + sum;
    }
}
