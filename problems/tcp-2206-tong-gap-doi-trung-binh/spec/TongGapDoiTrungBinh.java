package samples;

import judge.ProblemSpec;
import java.util.*;

public final class TongGapDoiTrungBinh implements ProblemSpec {
    public TestData generate(Random random) {
        int offset = random.nextInt(-35, 35);
        int scale = random.nextInt(1, 8);
        String input = csv(new int[]{offset - 6 * scale, offset - 4 * scale, offset - 2 * scale, offset + scale, offset + 8 * scale});
        return new TestData(Map.of("input", input));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }
    static String solve(String input) {
        int[] values = numbers(input);
        long target = 2 * Arrays.stream(values).asLongStream().sum();
        long best = Long.MAX_VALUE;
        int first = 0, second = 1;
        for (int left = 0; left < values.length; left++) {
            for (int right = left + 1; right < values.length; right++) {
                long distance = Math.abs(((long) values[left] + values[right]) * values.length - target);
                if (distance < best) {
                    best = distance;
                    first = left;
                    second = right;
                }
            }
        }
        return values[first] + "," + values[second];
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
    public Set<String> layouts() { return Set.of("pair"); }
    public Object layout(String name, String text) {
        if (!text.matches("-?[0-9]+,-?[0-9]+")) throw new IllegalArgumentException();
        return Arrays.stream(numbers(text)).sorted().boxed().toList();
    }
}
