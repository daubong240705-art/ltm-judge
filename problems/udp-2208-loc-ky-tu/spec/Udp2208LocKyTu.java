package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2208LocKyTu implements ProblemSpec {
    public TestData generate(Random random) {
        String payload = "ba!aZb" + random.nextInt(10) + "Q";
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        return payload.codePoints().filter(Character::isLetter).distinct().mapToObj(Character::toString).collect(java.util.stream.Collectors.joining());
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
