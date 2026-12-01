package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2207NhoThuHaiVaLonThu2 implements ProblemSpec {
    public TestData generate(Random random) {
        int[] values = random.ints(50, -20, 21).toArray();
        values[0] = values[1] = -21;
        values[2] = values[3] = 21;
        String payload = csv(values);
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        int[] sorted = Arrays.stream(numbers(payload)).distinct().sorted().toArray();
        return sorted[sorted.length - 2] + "," + sorted[1];
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
