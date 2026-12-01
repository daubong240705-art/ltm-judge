package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2208SapXepChuoi implements ProblemSpec {
    public TestData generate(Random random) {
        String input = "zeta  beta Zebra apple word" + random.nextInt(100);
        return new TestData(Map.of("input", input));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData test) {
        var input = (String) test.bindings().get("input");
        var result = solve(input);
        return new ExpectedData(Map.of("result", result.result()));
    }
    record Result(String result) {}
    static Result solve(String input) {
        String[] words = input.strip().split("\\s+");
        Arrays.sort(words);
        return new Result(String.join(" ", words));
    }
}
