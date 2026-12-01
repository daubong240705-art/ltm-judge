package samples;

import judge.ProblemSpec;
import java.util.*;

public final class LuyThua implements ProblemSpec {
    public TestData generate(Random random) {
        String input = random.nextInt(2, 8) + "|" + random.nextInt(2, 11);
        return new TestData(Map.of("input", input));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }
    static String solve(String input) {
        int[] values = numbers(input);
        return java.math.BigInteger.valueOf(values[0]).pow(values[1]).toString();
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
