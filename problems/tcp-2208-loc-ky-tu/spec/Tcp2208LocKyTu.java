package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2208LocKyTu implements ProblemSpec {
    public TestData generate(Random random) {
        String input = "ba!aZb " + random.nextInt(10) + "Q";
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
        return new Result(input.chars().filter(Character::isLetter).distinct().mapToObj(Character::toString).collect(java.util.stream.Collectors.joining()));
    }
}
