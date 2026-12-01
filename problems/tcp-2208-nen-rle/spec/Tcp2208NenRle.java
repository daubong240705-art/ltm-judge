package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2208NenRle implements ProblemSpec {
    public TestData generate(Random random) {
        String input = "hello  a" + "b".repeat(random.nextInt(2, 13)) + "c book";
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
        var result = new StringJoiner(" ");
        for (String word : input.strip().split("\\s+")) {
            String reversed = new StringBuilder(word).reverse().toString();
            var encoded = new StringBuilder();
            int start = 0;
            while (start < reversed.length()) {
                int end = start + 1;
                while (end < reversed.length() && reversed.charAt(end) == reversed.charAt(start)) end++;
                encoded.append(reversed.charAt(start));
                if (end - start > 1) encoded.append(end - start);
                start = end;
            }
            result.add(encoded.toString());
        }
        return new Result(result.toString());
    }
}
