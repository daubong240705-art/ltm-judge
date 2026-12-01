package judge;

import java.util.*;

final class DecimalToRomanSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        int[] boundaries = {1, 4, 9, 40, 49, 58, 90, 99, 400, 444, 900, 944, 1999, 3999};
        int value = random.nextBoolean() ? boundaries[random.nextInt(boundaries.length)] : random.nextInt(1, 4000);
        String input = Integer.toString(value);
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        String input = (String) test.bindings().get("input");
        String result = roman(Integer.parseInt(input));
        return new ExpectedData(Map.of("result", result));
    }

    private static String roman(int number) {
        int[] values = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] digits = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        var output = new StringBuilder();
        for (int index = 0; index < values.length; index++) {
            output.append(digits[index].repeat(number / values[index]));
            number %= values[index];
        }
        return output.toString();
    }
}
