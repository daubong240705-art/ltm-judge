package samples;

import judge.ProblemSpec;
import java.util.*;

public final class ExternalSumAverageVariance implements ProblemSpec {
    public TestData generate(Random random) {
        int n = random.nextInt(5, 16);
        var values = new ArrayList<Integer>();
        for (int i = 0; i < n; i++) values.add(random.nextInt(1, 21));
        return new TestData(Map.of("n", n, "values", values));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        var values = (List<Integer>) input.bindings().get("values");
        int n = values.size(), sum = 0;
        for (int v : values) sum += v;
        float average = (float) sum / n, variance = 0;
        for (int v : values) variance += (v - average) * (v - average);
        variance /= n;
        return new ExpectedData(Map.of("sum", sum, "average", average, "variance", variance));
    }
}
