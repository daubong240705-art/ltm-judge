package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2208SapXepTheoDoDai implements ProblemSpec {
    public TestData generate(Random random) {
        String input = "zebra  apple b a " + "short word".substring(random.nextInt(1,5));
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
        Arrays.sort(words, Comparator.comparingInt(String::length));
        return new Result(String.join(", ", words));
    }
}
