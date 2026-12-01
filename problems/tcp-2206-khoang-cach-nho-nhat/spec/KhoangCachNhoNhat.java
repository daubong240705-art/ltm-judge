package samples;

import judge.ProblemSpec;
import java.util.*;

public final class KhoangCachNhoNhat implements ProblemSpec {
    public TestData generate(Random random) {
        int offset = random.nextInt(-40, 40);
        String input = csv(new int[]{offset + 11, offset + 6, offset, offset + 10, offset + 5});
        return new TestData(Map.of("input", input));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }
    static String solve(String input) {
        int[] values = numbers(input);
        Arrays.sort(values);
        long best = Long.MAX_VALUE;
        int pair = 1;
        for (int index = 1; index < values.length; index++) {
            long distance = (long) values[index] - values[index - 1];
            if (distance <= best) {
                best = distance;
                pair = index;
            }
        }
        return best + "," + values[pair - 1] + "," + values[pair];
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
