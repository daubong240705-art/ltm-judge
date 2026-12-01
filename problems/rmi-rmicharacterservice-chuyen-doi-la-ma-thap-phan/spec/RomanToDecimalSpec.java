package judge;

import java.util.*;

final class RomanToDecimalSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        int[] boundaries = {1, 4, 9, 40, 49, 58, 90, 99, 400, 444, 900, 944, 1999, 3999};
        int value = random.nextBoolean() ? boundaries[random.nextInt(boundaries.length)] : random.nextInt(1, 4000);
        String input = roman(value);
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        String input = (String) test.bindings().get("input");
        int total = 0;
        int previous = 0;
        for (int index = input.length() - 1; index >= 0; index--) {
            int value = VALUES.get(input.charAt(index));
            total += value < previous ? -value : value;
            previous = value;
        }
        String result = Integer.toString(total);
        return new ExpectedData(Map.of("result", result));
    }

    private static final Map<Character, Integer> VALUES = Map.of('I', 1, 'V', 5, 'X', 10, 'L', 50, 'C', 100, 'D', 500, 'M', 1000);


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
