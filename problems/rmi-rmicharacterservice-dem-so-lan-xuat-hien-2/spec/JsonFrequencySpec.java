package judge;

import java.util.*;

final class JsonFrequencySpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String alphabet = "BAcab!? ";
        var text = new StringBuilder("B A");
        for (int index = random.nextInt(6, 24); index > 0; index--) text.append(alphabet.charAt(random.nextInt(alphabet.length())));
        String input = text.toString();
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        String input = (String) test.bindings().get("input");
        var output = new StringJoiner(", ", "{", "}");
        input.chars().distinct().forEach(letter -> output.add(Json.write(String.valueOf((char) letter))
                + ": " + input.chars().filter(candidate -> candidate == letter).count()));
        String result = output.toString();
        return new ExpectedData(Map.of("result", result));
    }
}
