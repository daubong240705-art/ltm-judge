package samples;

import judge.ProblemSpec;
import java.util.*;

public final class TongCacSo implements ProblemSpec {
    public TestData generate(Random random) {
        String input = random.ints(4, -30, 31).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining("|"));
        return new TestData(Map.of("input", input));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }
    static String solve(String input) {
        return Long.toString(Arrays.stream(numbers(input)).asLongStream().sum());
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
