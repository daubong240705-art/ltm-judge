package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2207MaHoaCaesar implements ProblemSpec {
    public TestData generate(Random random) {
        String payload = "Abc XYZ!?;" + random.nextInt(1, 13);
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        int separator = payload.lastIndexOf(';');
        int shift = Integer.parseInt(payload.substring(separator + 1));
        var result = new StringBuilder();
        for (char value : payload.substring(0, separator).toCharArray()) {
            char base = value >= 'A' && value <= 'Z' ? 'A' : value >= 'a' && value <= 'z' ? 'a' : 0;
            result.append(base == 0 ? value : (char) (base + Math.floorMod(value - base - shift, 26)));
        }
        return result.toString();
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
