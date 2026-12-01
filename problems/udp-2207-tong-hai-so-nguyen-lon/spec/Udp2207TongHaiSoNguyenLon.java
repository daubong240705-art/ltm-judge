package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2207TongHaiSoNguyenLon implements ProblemSpec {
    public TestData generate(Random random) {
        String first = "1" + random.ints(99, 0, 10).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining());
        String second = "9" + random.ints(99, 0, 10).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining());
        String payload = first + ";" + second;
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        String[] fields = payload.split(";", 2);
        var first = new java.math.BigInteger(fields[0]);
        var second = new java.math.BigInteger(fields[1]);
        return first.add(second) + "," + first.subtract(second);
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
