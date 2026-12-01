package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2208TimTuDaiNhat implements ProblemSpec {
    public TestData generate(Random random) {
        String input = "short  " + "abcdefghijklmnopqrst".substring(0, random.nextInt(10, 20)) + " end";
        return new TestData(Map.of("input", input));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData test) {
        var input = (String) test.bindings().get("input");
        var result = solve(input);
        return new ExpectedData(Map.of("longest", result.longest(), "index", result.index()));
    }
    record Result(String longest, String index) {}
    static Result solve(String input) {
        String longest = "";
        for (String word : input.strip().split("\\s+")) if (word.length() > longest.length()) longest = word;
        return new Result(longest, Integer.toString(input.indexOf(longest)));
    }
}
