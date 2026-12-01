package samples;

import judge.ProblemSpec;
import java.util.*;

public final class DayConLienTiepKhongLapDaiNhat implements ProblemSpec {
    public TestData generate(Random random) {
        int length = random.nextBoolean() ? 10 : random.nextInt(11, 1001);
        int offset = random.nextInt(21);
        String cycle = "abcdef".chars().mapToObj(code -> Character.toString(code + offset)).collect(java.util.stream.Collectors.joining());
        String input = cycle.repeat((length + 5) / 6).substring(0, length);
        return new TestData(Map.of("input", input));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }
    static String solve(String input) {
        int left = 0, start = 0, length = 0;
        Map<Character,Integer> previous = new HashMap<>();
        for (int right = 0; right < input.length(); right++) {
            Integer index = previous.put(input.charAt(right), right);
            if (index != null) left = Math.max(left, index + 1);
            if (right - left + 1 > length) {
                length = right - left + 1;
                start = left;
            }
        }
        return input.substring(start, start + length) + ";" + length;
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
