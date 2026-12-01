package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2208KyTuXuatHienNhieuLanNhat implements ProblemSpec {
    public TestData generate(Random random) {
        String payload = "a8bc8d8ea" + (char) random.nextInt(102, 123);
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        var count = new LinkedHashMap<Character,Integer>();
        for (char value : payload.toCharArray()) count.merge(value, 1, Integer::sum);
        char best = Collections.max(count.entrySet(), Map.Entry.comparingByValue()).getKey();
        var result = new StringBuilder().append(best).append(':');
        for (int index = 0; index < payload.length(); index++) if (payload.charAt(index) == best) result.append(index + 1).append(',');
        return result.toString();
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
