package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Difference implements ProblemSpec {
    public TestData generate(Random random) {
        String alphabet = "ABCabc123 !?\u00e9";
        StringBuilder first = new StringBuilder("AACc");
        int length = random.nextInt(8, 30);
        for (int index = 0; index < length; index++) first.append(alphabet.charAt(random.nextInt(alphabet.length())));
        String second = random.nextBoolean() ? "Ac?" : "Ac1 ";
        return new TestData(Map.of("first", first.toString(), "second", second));
    }
    public ExpectedData expected(TestData input) {
        String first = (String) input.bindings().get("first"), second = (String) input.bindings().get("second");
        for (char blocked : second.toCharArray()) first = first.replace(String.valueOf(blocked), "");
        return new ExpectedData(Map.of("difference", first));
    }
}
