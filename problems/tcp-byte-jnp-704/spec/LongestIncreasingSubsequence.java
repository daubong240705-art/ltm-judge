package samples;

import java.util.Map;
import java.util.Random;
import java.util.StringJoiner;
import judge.ProblemSpec;
public final class LongestIncreasingSubsequence implements ProblemSpec {
    @Override
    public TestData generate(Random random) {
        var values = new StringJoiner(",");
        int base = random.nextInt(-30, 31);
        int[] offsets = switch (random.nextInt(5)) {
            case 0 -> new int[]{3, 1, 4, 2};
            case 1 -> new int[]{2, 1, 3};
            case 2 -> new int[]{1, 1, 2, 2, 3};
            case 3 -> new int[]{3, 2, 1};
            default -> random.ints(random.nextInt(1, 30), -8, 9).toArray();
        };
        for (int offset : offsets) values.add(Integer.toString(base + offset));
        return new TestData(Map.of("input", values.toString()));
    }

    @Override
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }

    static String solve(String input) {
        int[] values = java.util.Arrays.stream(input.split(",")).mapToInt(Integer::parseInt).toArray();
        int[] lengths = new int[values.length];
        int best = 0;
        for (int end = 0; end < values.length; end++) {
            lengths[end] = 1;
            for (int prior = 0; prior < end; prior++) {
                if (values[prior] < values[end]) lengths[end] = Math.max(lengths[end], lengths[prior] + 1);
            }
            if (lengths[end] > lengths[best]) best = end;
        }
        var path = new java.util.ArrayDeque<String>();
        int end = best;
        path.addFirst(Integer.toString(values[end]));
        while (lengths[end] > 1) {
            for (int prior = 0; prior < end; prior++) {
                if (lengths[prior] + 1 == lengths[end] && values[prior] < values[end]) {
                    end = prior;
                    path.addFirst(Integer.toString(values[end]));
                    break;
                }
            }
        }
        return String.join(",", path) + ";" + lengths[best];
    }
}
