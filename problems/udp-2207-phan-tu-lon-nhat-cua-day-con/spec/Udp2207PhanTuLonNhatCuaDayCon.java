package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2207PhanTuLonNhatCuaDayCon implements ProblemSpec {
    public TestData generate(Random random) {
        int size = random.nextInt(8, 24), window = random.nextInt(2, size);
        String payload = size + ";" + window + ";" + csv(random.ints(size, -50, 0).toArray());
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        String[] fields = payload.split(";", 3);
        int size = Integer.parseInt(fields[0]), window = Integer.parseInt(fields[1]);
        int[] values = numbers(fields[2]);
        var result = new StringJoiner(",");
        for (int start = 0; start <= size - window; start++) {
            int best = Integer.MIN_VALUE;
            for (int index = start; index < start + window; index++) best = Math.max(best, values[index]);
            result.add(Integer.toString(best));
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
