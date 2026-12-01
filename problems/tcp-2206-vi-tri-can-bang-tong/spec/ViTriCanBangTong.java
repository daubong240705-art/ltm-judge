package samples;

import judge.ProblemSpec;
import java.util.*;

public final class ViTriCanBangTong implements ProblemSpec {
    public TestData generate(Random random) {
        int scale = random.nextInt(1, 20);
        String input = " " + csv(new int[]{3 * scale, 7 * scale, 2 * scale, 5 * scale, 8 * scale, scale});
        return new TestData(Map.of("input", input));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }
    static String solve(String input) {
        int[] values = numbers(input);
        long left = 0, right = Arrays.stream(values).asLongStream().sum(), best = Long.MAX_VALUE;
        String result = "";
        for (int index = 0; index < values.length; index++) {
            right -= values[index];
            long difference = Math.abs(left - right);
            if (difference < best) {
                best = difference;
                result = index + "," + left + "," + right + "," + best;
            }
            left += values[index];
        }
        return result;
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
