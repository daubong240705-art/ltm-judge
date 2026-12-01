package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2208DemSoLanXuatHien implements ProblemSpec {
    public TestData generate(Random random) {
        String input = "baB2bb aa22!" + random.nextInt(10);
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
        var frequency = new LinkedHashMap<Integer, Integer>();
        input.chars().filter(Character::isLetterOrDigit).forEach(value -> frequency.merge(value, 1, Integer::sum));
        var result = new StringBuilder();
        frequency.forEach((value, count) -> {
            if (count > 1) result.appendCodePoint(value).append(':').append(count).append(',');
        });
        return new Result(result.toString());
    }
}
