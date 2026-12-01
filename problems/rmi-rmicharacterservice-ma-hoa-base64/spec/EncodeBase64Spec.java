package judge;

import java.util.*;

final class EncodeBase64Spec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz 0123456789!?\u00e9\u0110\u1ec7";
        var text = new StringBuilder();
        for (int index = random.nextInt(1, 31); index > 0; index--) text.append(alphabet.charAt(random.nextInt(alphabet.length())));
        String input = text.toString();
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        String input = (String) test.bindings().get("input");
        String result = Base64.getEncoder().encodeToString(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return new ExpectedData(Map.of("result", result));
    }
}
