package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2207TimSoConThieu implements ProblemSpec {
    public TestData generate(Random random) {
        int limit = random.nextInt(8, 100);
        String payload = limit + ";3,1,3,5," + limit;
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        String[] fields = payload.split(";", 2);
        int limit = Integer.parseInt(fields[0]);
        var present = new HashSet<Integer>();
        for (int value : numbers(fields[1])) present.add(value);
        var result = new StringJoiner(",");
        for (int value = 1; value <= limit; value++) if (!present.contains(value)) result.add(Integer.toString(value));
        return result.toString();
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
