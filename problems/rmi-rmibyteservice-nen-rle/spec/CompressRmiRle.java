package judge;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class CompressRmiRle implements ProblemSpec {
    @Override public TestData generate(Random random) {
        var input = new ByteArrayOutputStream();
        byte first = (byte) random.nextInt();
        int groups = random.nextInt(3, 7);
        for (int group = 0; group < groups; group++) {
            int length = random.nextInt(2, 8);
            for (int index = 0; index < length; index++) input.write(first + (group & 1));
        }
        return new TestData(Map.of("input", input.toByteArray()));
    }

    @Override public ExpectedData expected(TestData test) {
        byte[] input = (byte[]) test.bindings().get("input");
        byte[] result = new byte[2 * input.length];
        int count = 0;
        for (int start = 0; start < input.length;) {
            int end = start + 1;
            while (end < input.length && input[end] == input[start]) end++;
            result[count++] = input[start];
            result[count++] = (byte) (end - start);
            start = end;
        }
        return new ExpectedData(Map.of("result", Arrays.copyOf(result, count)));
    }
}
