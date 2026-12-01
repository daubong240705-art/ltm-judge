package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2208LocKyTuThanhHaiChuoi implements ProblemSpec {
    public TestData generate(Random random) {
        String input = "t#Y@z" + random.nextInt(100) + "!x";
        return new TestData(Map.of("input", input));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData test) {
        var input = (String) test.bindings().get("input");
        var result = solve(input);
        return new ExpectedData(Map.of("lettersDigits", result.lettersDigits(), "specials", result.specials()));
    }
    record Result(String lettersDigits, String specials) {}
    static Result solve(String input) {
        var lettersDigits = new StringBuilder();
        var specials = new StringBuilder();
        input.codePoints().forEach(value -> (Character.isLetterOrDigit(value) ? lettersDigits : specials).appendCodePoint(value));
        return new Result(lettersDigits.toString(), specials.toString());
    }
}
