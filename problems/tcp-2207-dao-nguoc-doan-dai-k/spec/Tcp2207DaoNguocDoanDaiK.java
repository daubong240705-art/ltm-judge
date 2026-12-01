package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2207DaoNguocDoanDaiK implements ProblemSpec {
    public TestData generate(Random random) {
        int k = random.nextInt(3, 8);
        String list = random.ints(2 * k + 2, -20, 21).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
        return new TestData(Map.of("k", k, "list", list));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        var k = (Integer) input.bindings().get("k");
        var list = (String) input.bindings().get("list");
        var result = solve(k, list);
        return new ExpectedData(Map.of("result", result.result()));
    }
    record Result(String result) {}
    static Result solve(int k, String list) {
        String[] values = list.split(",");
        var output = new StringJoiner(",");
        for (int start = 0; start < values.length; start += k) {
            for (int index = Math.min(start + k, values.length) - 1; index >= start; index--) output.add(values[index]);
        }
        return new Result(output.toString());
    }
}
