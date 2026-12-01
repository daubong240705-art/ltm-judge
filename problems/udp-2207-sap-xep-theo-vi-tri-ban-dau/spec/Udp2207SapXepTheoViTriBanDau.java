package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Udp2207SapXepTheoViTriBanDau implements ProblemSpec {
    public TestData generate(Random random) {
        String payload = "apple:3,zoo:1,word" + (char) random.nextInt(97, 123) + ":2";
        return new TestData(Map.of("request", Long.toUnsignedString(random.nextLong(), 36), "payload", payload));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("payload"))));
    }
    static String solve(String payload) {
        var ordered = new TreeMap<Integer,String>();
        for (String entry : payload.split(",")) {
            String[] fields = entry.split(":", 2);
            ordered.put(Integer.parseInt(fields[1]), fields[0]);
        }
        return String.join(",", ordered.values());
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
