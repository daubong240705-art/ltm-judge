package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2208DemSoLanXuatHien implements ProblemSpec {
    public TestData generate(Random random) {
        String payload = "abbacbAA" + (char) random.nextInt(100, 123);
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        var count = new LinkedHashMap<Integer,Integer>();
        payload.codePoints().forEach(value -> count.merge(value, 1, Integer::sum));
        var result = new StringBuilder();
        count.forEach((value, frequency) -> result.append(frequency).appendCodePoint(value));
        return result.toString();
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
