package samples;

import java.util.Map;
import java.util.Random;
import java.util.StringJoiner;
import judge.ProblemSpec;
public final class PipeSeparatedSum implements ProblemSpec {
    @Override
    public TestData generate(Random random) {
        var values = new StringJoiner("|");
        int length = random.nextInt(1, 15);
        for (int index = 0; index < length; index++) {
            values.add(Long.toString(random.nextLong(-5_000_000_000L, 5_000_000_001L)));
        }
        return new TestData(Map.of("input", values.toString()));
    }

    @Override
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }

    static String solve(String input) {
        var total = java.math.BigInteger.ZERO;
        for (String value : input.split("\\|")) total = total.add(new java.math.BigInteger(value));
        return total.toString();
    }
}
