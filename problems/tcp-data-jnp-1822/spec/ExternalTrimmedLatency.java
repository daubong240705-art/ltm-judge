package samples;

import judge.ProblemSpec;
import java.util.*;

public final class ExternalTrimmedLatency implements ProblemSpec {
    public TestData generate(Random random) {
        int n = random.nextInt(4, 21);
        var values = new ArrayList<Double>();
        for (int i = 0; i < n; i++) values.add(random.nextInt(500, 20001) / 100.0);
        return new TestData(Map.of("n", n, "values", values));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((List<Double>) input.bindings().get("values"))));
    }
    static String solve(List<Double> values) {
        int n = values.size();
        double sum = 0, min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
        for (double v : values) { sum += v; min = Math.min(min, v); max = Math.max(max, v); }
        double trimmed = (sum - min - max) / (n - 2);
        double average = sum / n, squares = 0;
        for (double v : values) squares += (v - average) * (v - average);
        double stddev = Math.sqrt(squares / n);
        int outliers = 0; for (double v : values) if (v > average + stddev) outliers++;
        return String.format(Locale.US, "trimmedAvg=%.2f;stddev=%.2f;outliers=%d", trimmed, stddev, outliers);
    }
}
