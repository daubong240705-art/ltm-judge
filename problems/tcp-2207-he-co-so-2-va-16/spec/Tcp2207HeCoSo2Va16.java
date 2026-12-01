package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2207HeCoSo2Va16 implements ProblemSpec {
    public TestData generate(Random random) {
        int number = 16 * random.nextInt(1, 2048) + random.nextInt(10, 16);
        return new TestData(Map.of("number", number));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        var number = (Integer) input.bindings().get("number");
        var result = solve(number);
        return new ExpectedData(Map.of("result", result.result()));
    }
    record Result(String result) {}
    static Result solve(int number) {
        return new Result(Integer.toString(number, 2) + ";" + Integer.toString(number, 16).toUpperCase(Locale.ROOT));
    }
}
