package samples;

import judge.ProblemSpec;
import java.util.*;

public final class DigitSum implements ProblemSpec {
    public TestData generate(Random random) {
        StringBuilder digits = new StringBuilder(Integer.toString(random.nextInt(1, 10)));
        int length = random.nextInt(25, 160);
        for (int index = 1; index < length; index++) digits.append(random.nextInt(10));
        return new TestData(Map.of("digits", digits.toString(), "requestId", Long.toUnsignedString(random.nextLong(), 36)));
    }
    public ExpectedData expected(TestData input) {
        int sum = 0;
        for (char digit : ((String) input.bindings().get("digits")).toCharArray()) sum += Character.digit(digit, 10);
        return new ExpectedData(Map.of("sum", Integer.toString(sum)));
    }
    public Set<String> layouts() { return Set.of("unsignedDecimal"); }
    public Object layout(String name, String text) {
        if (!text.matches("[0-9]+")) throw new IllegalArgumentException();
        return text;
    }
}
