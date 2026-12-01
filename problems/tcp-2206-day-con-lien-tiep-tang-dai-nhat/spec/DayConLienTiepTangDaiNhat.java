package samples;

import judge.ProblemSpec;
import java.util.*;

public final class DayConLienTiepTangDaiNhat implements ProblemSpec {
    public TestData generate(Random random) {
        int start = random.nextInt(-40, 40);
        String input = csv(new int[]{start, start + 1, start + 2, start - 3, start - 3, start - 2});
        return new TestData(Map.of("input", input));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }
    static String solve(String input) {
        int[] values = numbers(input);
        int best = 1, run = 1;
        for (int index = 1; index < values.length; index++) {
            run = values[index] > values[index - 1] ? run + 1 : 1;
            best = Math.max(best, run);
        }
        return Integer.toString(best);
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
