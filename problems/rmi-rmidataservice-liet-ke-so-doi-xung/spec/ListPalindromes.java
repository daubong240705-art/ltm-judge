package judge;

import java.util.*;

final class ListPalindromes implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("input", bounds(random)));
    }

    @Override public ExpectedData expected(TestData test) {
        Object input = test.bindings().get("input");
        var result = new ArrayList<Integer>();
        String[] bounds = ((String) input).split(";");
        for (int number = Integer.parseInt(bounds[0]); number < Integer.parseInt(bounds[1].trim()); number++) {
            String digits = Integer.toString(number);
            if (digits.contentEquals(new StringBuilder(digits).reverse())) result.add(number);
        }
        return new ExpectedData(Map.of("result", result));
    }

    private static String bounds(Random random) {
        int start = random.nextInt(1, 1000);
        return start + "; " + (start + random.nextInt(1, 180));
    }
}
