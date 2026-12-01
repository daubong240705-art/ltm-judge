package samples;

import java.util.Map;
import java.util.Random;
import java.util.StringJoiner;
import judge.ProblemSpec;
public final class UnsignedByteChecksum implements ProblemSpec {
    @Override
    public TestData generate(Random random) {
        var values = new StringJoiner(",");
        int length = random.nextInt(3, 45);
        for (int index = 0; index < length; index++) values.add(Integer.toString(random.nextInt(256)));
        return new TestData(Map.of("input", values.toString()));
    }

    @Override
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }

    static String solve(String input) {
        int checksum = 0;
        for (String value : input.split(",")) checksum = (checksum + Integer.parseInt(value)) & 0xff;
        return Integer.toString(checksum);
    }
}
