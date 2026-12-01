package judge;

import java.util.*;
import RMI.*;

final class ExternalRmiStatistics implements ProblemSpec {
    @Override public TestData generate(Random random) {
        var values = new StringJoiner(",");
        for (int index = 0, size = random.nextInt(4, 28); index < size; index++) {
            values.add(java.math.BigDecimal.valueOf(random.nextInt(-10000, 10001), 2).toPlainString());
        }
        return new TestData(Map.of("input", values.toString()));
    }

    @Override public ExpectedData expected(TestData test) {
        String csv = (String) test.bindings().get("input");
        var values = Arrays.stream(csv.split(",")).map(java.math.BigDecimal::new).sorted().toList();
        double mean = values.stream().mapToDouble(java.math.BigDecimal::doubleValue).average().orElseThrow();
        double variance = values.stream().mapToDouble(value -> Math.pow(value.doubleValue() - mean, 2)).average().orElseThrow();
        int percentile = values.size() - values.size() / 20 - 1;
        String result = String.format(Locale.ROOT, "average=%.2f;stddev=%.2f;p95=%.2f",
                mean, Math.sqrt(variance), values.get(percentile));
        return new ExpectedData(Map.of("result", result));
    }
}
