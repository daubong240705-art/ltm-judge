package judge;

import java.util.*;

final class FrequencySpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        var text = new StringBuilder("BAABBC");
        for (int index = 0, count = random.nextInt(1, 22); index < count; index++) text.append((char) ('A' + random.nextInt(7)));
        var data = text.toString();
        return new TestData(Map.of("input", data));
    }

    @Override public ExpectedData expected(TestData input) {
        Object data = input.bindings().get("input");
        String text = (String) data;
        var output = new StringBuilder();
        text.chars().distinct().forEach(letter -> output.append((char) letter).append(text.chars().filter(item -> item == letter).count()));
        return result(output.toString());
    }

    private static ExpectedData result(Object value) { return new ExpectedData(Map.of("result", value)); }
}
