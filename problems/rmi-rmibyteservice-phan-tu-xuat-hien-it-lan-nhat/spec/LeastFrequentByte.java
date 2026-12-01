package judge;

import java.util.*;

final class LeastFrequentByte implements ProblemSpec {
    @Override public TestData generate(Random random) {
        byte[] input = new byte[random.nextInt(4, 16) + 2];
        int offset = random.nextInt(2, 252);
        for (int index = 0; index < input.length - 2; index++) input[index] = (byte) (offset + random.nextInt(4));
        input[input.length - 2] = (byte) (offset - 1);
        input[input.length - 1] = (byte) (offset - 2);
        for (int index = input.length - 1; index > 0; index--) {
            int other = random.nextInt(index + 1);
            byte saved = input[index];
            input[index] = input[other];
            input[other] = saved;
        }
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        byte[] input = (byte[]) test.bindings().get("input");
        int[] counts = new int[256];
        for (byte value : input) counts[Byte.toUnsignedInt(value)]++;
        byte best = input[0];
        for (byte value : input) {
            if (counts[Byte.toUnsignedInt(value)] < counts[Byte.toUnsignedInt(best)]) best = value;
        }
        return new ExpectedData(Map.of("result", new byte[] {best, (byte) counts[Byte.toUnsignedInt(best)]}));
    }
}
