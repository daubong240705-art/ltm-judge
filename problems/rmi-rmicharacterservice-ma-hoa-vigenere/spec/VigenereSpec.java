package judge;

import java.util.*;

final class VigenereSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        var key = new StringBuilder();
        var text = new StringBuilder();
        for (int index = random.nextInt(2, 7); index > 0; index--) key.append(alphabet.charAt(random.nextInt(26)));
        for (int index = random.nextInt(8, 27); index > 0; index--) text.append(alphabet.charAt(random.nextInt(alphabet.length())));
        String input = key + ";" + text;
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        String input = (String) test.bindings().get("input");
        int separator = input.indexOf(';');
        var output = new StringBuilder();
        for (int index = separator + 1; index < input.length(); index++) {
            char letter = input.charAt(index);
            char base = Character.isUpperCase(letter) ? 'A' : 'a';
            int shift = input.charAt((index - separator - 1) % separator) - 'A';
            output.append((char) (base + (letter - base + shift) % 26));
        }
        String result = output.toString();
        return new ExpectedData(Map.of("result", result));
    }
}
