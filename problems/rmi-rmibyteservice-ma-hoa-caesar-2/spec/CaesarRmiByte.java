package judge;

import java.util.Map;
import java.util.Random;

final class CaesarRmiByte implements ProblemSpec {
    @Override public TestData generate(Random random) {
        byte[] input = new byte[random.nextInt(5, 33)];
        for (int index = 0; index < input.length; index++) input[index] = (byte) random.nextInt(32, 127);
        input[random.nextInt(input.length)] = (byte) random.nextInt(128 - input.length, 127);
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        byte[] input = (byte[]) test.bindings().get("input");
        byte[] result = new byte[input.length];
        for (int index = 0; index < input.length; index++) result[index] = (byte) (input[index] + input.length);
        return new ExpectedData(Map.of("result", result));
    }
}
