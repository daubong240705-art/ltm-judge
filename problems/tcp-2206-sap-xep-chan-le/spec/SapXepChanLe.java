package samples;

import judge.ProblemSpec;
import java.util.*;

public final class SapXepChanLe implements ProblemSpec {
    public TestData generate(Random random) {
        int offset = 2 * random.nextInt(-15, 15);
        String input = csv(new int[]{offset + 4, offset + 5, offset, offset + 1, offset + 3, offset});
        return new TestData(Map.of("input", input));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }
    static String solve(String input) {
        int[] values = numbers(input);
        int[] even = Arrays.stream(values).filter(value -> value % 2 == 0).sorted().toArray();
        int[] odd = Arrays.stream(values).filter(value -> value % 2 != 0).sorted().toArray();
        return Arrays.toString(even) + ";" + Arrays.toString(odd);
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
