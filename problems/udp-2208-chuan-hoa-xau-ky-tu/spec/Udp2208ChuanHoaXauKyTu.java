package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2208ChuanHoaXauKyTu implements ProblemSpec {
    public TestData generate(Random random) {
        String payload = "pROGrAMMING nETwOrK exAmPLE" + random.nextInt(100);
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        var result = new StringJoiner(" ");
        for (String word : payload.split(" ")) result.add(word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT));
        return result.toString();
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
