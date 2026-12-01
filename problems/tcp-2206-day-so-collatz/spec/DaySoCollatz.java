package samples;

import judge.ProblemSpec;
import java.util.*;

public final class DaySoCollatz implements ProblemSpec {
    public TestData generate(Random random) {
        String input = Integer.toString(random.nextInt(1, 400));
        return new TestData(Map.of("input", input));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }
    static String solve(String input) {
        long value = Long.parseLong(input);
        var output = new StringJoiner(" ");
        int count = 1;
        while (value != 1) {
            output.add(Long.toString(value));
            value = value % 2 == 0 ? value / 2 : 3 * value + 1;
            count++;
        }
        output.add("1");
        return output + "; " + count;
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
