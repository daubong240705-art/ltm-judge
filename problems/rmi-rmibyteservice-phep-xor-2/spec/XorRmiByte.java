package judge;

import java.util.Map;
import java.util.Random;

final class XorRmiByte implements ProblemSpec {
    @Override public TestData generate(Random random) {
        byte[] input = new byte[random.nextInt(5, 33)];
        for (int index = 0; index < input.length; index++) input[index] = (byte) random.nextInt(32, 127);
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        byte[] input = (byte[]) test.bindings().get("input");
        int[] key = {'P', 'T', 'I', 'T'};
        byte[] result = new byte[input.length];
        for (int offset = 0; offset < input.length; offset += key.length) {
            for (int index = 0; index < key.length && offset + index < input.length; index++) {
                result[offset + index] = (byte) (input[offset + index] ^ key[index]);
            }
        }
        return new ExpectedData(Map.of("result", result));
    }
}
