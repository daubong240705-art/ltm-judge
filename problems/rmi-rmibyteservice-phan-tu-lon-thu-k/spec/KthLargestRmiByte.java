package judge;

import java.util.Map;
import java.util.Random;

final class KthLargestRmiByte implements ProblemSpec {
    @Override public TestData generate(Random random) {
        int count = random.nextInt(8, 25);
        byte[] input = new byte[count + 1];
        int lower = random.nextBoolean() ? -128 : -5;
        int upper = lower == -128 ? 128 : 6;
        for (int index = 0; index < count; index++) input[index] = (byte) random.nextInt(lower, upper);
        input[count] = (byte) random.nextInt(1, count + 1);
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        byte[] input = (byte[]) test.bindings().get("input");
        int count = input.length - 1;
        int[] frequencies = new int[256];
        for (int index = 0; index < count; index++) frequencies[input[index] - Byte.MIN_VALUE]++;
        int remaining = input[count];
        int bucket = frequencies.length - 1;
        while (remaining > frequencies[bucket]) remaining -= frequencies[bucket--];
        byte selected = (byte) (bucket + Byte.MIN_VALUE);
        int position = 0;
        while (input[position] != selected) position++;
        byte[] result = {selected, (byte) (position + 1)};
        return new ExpectedData(Map.of("result", result));
    }
}
