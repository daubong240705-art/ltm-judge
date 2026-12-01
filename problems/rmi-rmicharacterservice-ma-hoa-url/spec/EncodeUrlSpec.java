package judge;

import java.util.*;

final class EncodeUrlSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~ +%/?&=#:@!";
        var text = new StringBuilder("A ");
        for (int index = random.nextInt(3, 26); index > 0; index--) text.append(alphabet.charAt(random.nextInt(alphabet.length())));
        String input = text.toString();
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        String input = (String) test.bindings().get("input");
        var encoded = new StringBuilder();
        var hex = HexFormat.of().withUpperCase();
        for (byte item : input.getBytes(java.nio.charset.StandardCharsets.US_ASCII)) {
            char letter = (char) item;
            if (Character.isLetterOrDigit(letter) || "-._~".indexOf(letter) >= 0) encoded.append(letter);
            else encoded.append('%').append(hex.toHexDigits(item));
        }
        String result = encoded.toString();
        return new ExpectedData(Map.of("result", result));
    }
}
