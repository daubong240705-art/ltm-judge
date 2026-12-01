package judge;

import java.util.*;

final class DecryptCaesarSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        var text = new StringBuilder();
        for (int index = random.nextInt(1, 31); index > 0; index--) text.append(alphabet.charAt(random.nextInt(alphabet.length())));
        String input = text.toString();
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        String input = (String) test.bindings().get("input");
        var output = new StringBuilder();
        int shift = input.length() % 7;
        for (char letter : input.toCharArray()) {
            char base = Character.isUpperCase(letter) ? 'A' : 'a';
            output.append((char) (base + Math.floorMod(letter - base - shift, 26)));
        }
        String result = output.toString();
        return new ExpectedData(Map.of("result", result));
    }
}
