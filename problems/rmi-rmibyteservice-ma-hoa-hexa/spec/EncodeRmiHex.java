package judge;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class EncodeRmiHex implements ProblemSpec {
    @Override public TestData generate(Random random) {
        byte[] input = new byte[random.nextInt(4, 40)];
        random.nextBytes(input);
        input[0] = (byte) random.nextInt(10, 16);
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        byte[] input = (byte[]) test.bindings().get("input");
        byte[] result = new byte[input.length * 2];
        for (int index = 0; index < input.length; index++) {
            int value = Byte.toUnsignedInt(input[index]);
            result[index * 2] = (byte) Character.forDigit(value >>> 4, 16);
            result[index * 2 + 1] = (byte) Character.forDigit(value & 15, 16);
        }
        return new ExpectedData(Map.of("result", result));
    }
}
