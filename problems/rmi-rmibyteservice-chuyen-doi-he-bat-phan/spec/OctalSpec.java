package judge;

import java.util.*;

final class OctalSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        var data = new byte[random.nextInt(4, 20)];
        random.nextBytes(data);
        data[0] = (byte) random.nextInt(128, 256);
        data[1] = (byte) random.nextInt(8);
        return new TestData(Map.of("input", data));
    }

    @Override public ExpectedData expected(TestData input) {
        Object data = input.bindings().get("input");
        byte[] output = new byte[((byte[]) data).length * 3];
        int offset = 0;
        for (byte item : (byte[]) data) {
            int value = Byte.toUnsignedInt(item);
            output[offset++] = (byte) ('0' + value / 64);
            output[offset++] = (byte) ('0' + value / 8 % 8);
            output[offset++] = (byte) ('0' + value % 8);
        }
        return result(output);
    }

    private static ExpectedData result(Object value) { return new ExpectedData(Map.of("result", value)); }
}
