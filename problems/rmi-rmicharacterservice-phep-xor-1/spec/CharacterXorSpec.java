package judge;

import java.util.*;

final class CharacterXorSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        var key = new StringBuilder();
        var message = new StringBuilder();
        for (int index = random.nextInt(2, 7); index > 0; index--) key.append((char) ('A' + random.nextInt(26)));
        for (int index = random.nextInt(8, 27); index > 0; index--) message.append((char) (' ' + random.nextInt(95)));
        String input = key + ";" + message;
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        String input = (String) test.bindings().get("input");
        int separator = input.indexOf(';');
        var output = new StringBuilder();
        for (int index = separator + 1; index < input.length(); index++) {
            output.append((char) (input.charAt(index) ^ input.charAt((index - separator - 1) % separator)));
        }
        String result = output.toString();
        return new ExpectedData(Map.of("result", result));
    }
}
