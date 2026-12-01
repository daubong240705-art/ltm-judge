package samples;

import judge.ProblemSpec;
import java.util.*;

public final class ExternalTelemetryP95 implements ProblemSpec {
    public TestData generate(Random random) {
        int n = random.nextInt(20, 41);
        var values = new ArrayList<Double>();
        for (int i = 0; i < n; i++) values.add(random.nextInt(100, 10001) / 100.0);
        return new TestData(Map.of("n", n, "values", values));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((List<Double>) input.bindings().get("values"))));
    }
    static String solve(List<Double> values) {
        int n = values.size();
        double sum = 0; for (double v : values) sum += v;
        double average = sum / n;
        var sorted = new ArrayList<>(values); Collections.sort(sorted);
        double p95 = sorted.get((int) Math.ceil(n * 0.95) - 1);
        int above = 0; for (double v : values) if (v > average) above++;
        return String.format(Locale.US, "%.2f;%.2f;%d", average, p95, above);
    }
}
