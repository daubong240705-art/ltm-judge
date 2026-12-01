package judge;

import java.util.*;

final class PopulationVariance implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("input", random.ints(random.nextInt(1, 15), -60, 61).mapToObj(value -> Double.toString(value / 4.0)).collect(java.util.stream.Collectors.joining(","))));
    }

    @Override public ExpectedData expected(TestData test) {
        Object input = test.bindings().get("input");
        double[] values = Arrays.stream(((String) input).split(",")).mapToDouble(Double::parseDouble).toArray();
        double mean = Arrays.stream(values).average().orElseThrow();
        double variance = Arrays.stream(values).map(value -> (value - mean) * (value - mean)).average().orElseThrow();
        String result = String.format(Locale.ROOT, "%.2f : %.2f", variance, Math.sqrt(variance));
        return new ExpectedData(Map.of("result", result));
    }
}
