package judge;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class DecodeRmiBase64 implements ProblemSpec {
    @Override public TestData generate(Random random) {
        byte[] input = new byte[random.nextInt(4, 40)];
        random.nextBytes(input);
        return new TestData(Map.of("input", Base64.getEncoder().encode(input), "plain", input));
    }

    @Override public ExpectedData expected(TestData test) {
        byte[] input = (byte[]) test.bindings().get("input");
        return new ExpectedData(Map.of("result", test.bindings().get("plain")));
    }
}
