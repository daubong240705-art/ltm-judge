package samples;

import judge.ProblemSpec;
import java.util.*;

public final class LonThuHai implements ProblemSpec {
    public TestData generate(Random random) {
        int shift = random.nextInt(-60, 60);
        String input = csv(new int[]{shift + 1, shift + 9, shift + 2, shift + 13, shift + 9});
        return new TestData(Map.of("input", input));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }
    static String solve(String input) {
        int[] values = numbers(input);
        int second = Arrays.stream(values).distinct().sorted().toArray()[Arrays.stream(values).distinct().toArray().length - 2];
        int index = 0;
        while (values[index] != second) index++;
        return second + "," + index;
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
