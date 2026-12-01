package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2207LietKeSoNguyenTo implements ProblemSpec {
    public TestData generate(Random random) {
        String payload = Integer.toString(random.nextInt(4, 101));
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        int limit = Integer.parseInt(payload);
        var result = new StringJoiner(",");
        for (int candidate = 2, count = 0; count < limit; candidate++) {
            if (java.math.BigInteger.valueOf(candidate).isProbablePrime(100)) {
                result.add(Integer.toString(candidate));
                count++;
            }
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
