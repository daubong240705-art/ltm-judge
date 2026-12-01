package judge;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class PartitionRmiByte implements ProblemSpec {
    @Override public TestData generate(Random random) {
        byte[] input = new byte[random.nextInt(4, 40)];
        random.nextBytes(input);
        input[0] |= 1;
        input[1] &= ~1;
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        byte[] input = (byte[]) test.bindings().get("input");
        var ordered = new ArrayList<Byte>();
        for (byte value : input) ordered.add(value);
        ordered.sort(Comparator.comparingInt(value -> value & 1));
        byte[] result = new byte[input.length];
        for (int index = 0; index < result.length; index++) result[index] = ordered.get(index);
        return new ExpectedData(Map.of("result", result));
    }
}
