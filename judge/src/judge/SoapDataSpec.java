package judge;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

enum SoapDataSpec implements ProblemSpec {
    FACTORS, FREQUENCIES, DIVISORS, LARGEST, FRACTION, BINARY, OCTAL_HEX, DISTINCT, SUM, PARITY;

    @Override public TestData generate(Random random) {
        int size = random.nextInt(5, 18);
        Object input = switch (this) {
            case DIVISORS -> random.nextInt(1, 10_001) + random.nextInt(10_000) / 10_000.0;
            case FRACTION -> {
                // Luôn có phân số rút gọn được (tử chẵn hoặc chia hết cho 5) để lời giải quên rút gọn bị bắt.
                int k; do k = random.nextInt(-99_999, 100_000); while (k == 0 || (k % 2 != 0 && k % 5 != 0));
                yield k / 100.0;
            }
            case FACTORS -> numbers(random, size, 2, 5_001, List.of(28));
            case FREQUENCIES, DISTINCT -> numbers(random, size, 0, 11, List.of(3, 1, 3));
            case LARGEST -> numbers(random, size, 0, 40_001, List.of(3, 30, 34));
            case BINARY, OCTAL_HEX -> numbers(random, size, 0, 65_536, List.of(0, 10));
            case SUM -> numbers(random, size, -10_000, 10_001, List.of());
            case PARITY -> numbers(random, size, 0, 101, List.of(7, 4, 2, 3));
        };
        return new TestData(Map.of("input", input));
    }

    private static List<Integer> numbers(Random random, int size, int min, int bound, List<Integer> required) {
        var values = new ArrayList<>(required);
        random.ints(size - required.size(), min, bound).forEach(values::add);
        Collections.shuffle(values, random);
        return values;
    }

    @Override public ExpectedData expected(TestData input) {
        Object value = input.bindings().get("input");
        Object result = switch (this) {
            case DIVISORS -> divisors(((Number) value).intValue());
            case FRACTION -> fraction((double) value);
            default -> listResult(((List<?>) value).stream().map(Integer.class::cast).toList());
        };
        return new ExpectedData(Map.of("result", result));
    }

    private Object listResult(List<Integer> numbers) {
        return switch (this) {
            case FACTORS -> numbers.stream().map(SoapDataSpec::factors).toList();
            case FREQUENCIES -> frequencies(numbers);
            case LARGEST -> String.join("", numbers.stream().map(Object::toString)
                    .sorted((first, second) -> (second + first).compareTo(first + second)).toList());
            case BINARY -> numbers.stream().map(Integer::toBinaryString).toList();
            case OCTAL_HEX -> numbers.stream().map(number -> Integer.toOctalString(number) + "|"
                    + Integer.toHexString(number).toUpperCase(Locale.ROOT)).toList();
            case DISTINCT -> numbers.stream().distinct().toList();
            case SUM -> numbers.stream().mapToInt(Integer::intValue).sum();
            case PARITY -> alternate(numbers);
            default -> throw new IllegalStateException(name());
        };
    }

    private static String factors(int number) {
        var result = new StringJoiner(", ");
        for (int divisor = 2; divisor <= number / divisor; divisor++) {
            while (number % divisor == 0) {
                result.add(Integer.toString(divisor));
                number /= divisor;
            }
        }
        if (number > 1) result.add(Integer.toString(number));
        return result.toString();
    }

    private static List<String> frequencies(List<Integer> numbers) {
        var counts = new TreeMap<Integer, Integer>();
        numbers.forEach(number -> counts.merge(number, 1, Integer::sum));
        return counts.entrySet().stream().map(entry -> entry.getKey() + ", " + entry.getValue()).toList();
    }

    private static List<Integer> divisors(int number) {
        var result = new ArrayList<Integer>();
        for (int divisor = 1; divisor <= number; divisor++) if (number % divisor == 0) result.add(divisor);
        result.addFirst(result.size());
        return result;
    }

    private static List<Integer> fraction(double number) {
        var decimal = BigDecimal.valueOf(number).setScale(2);
        var numerator = decimal.unscaledValue();
        var denominator = BigInteger.TEN.pow(decimal.scale());
        var common = numerator.gcd(denominator);
        return List.of(numerator.divide(common).intValueExact(), denominator.divide(common).intValueExact());
    }

    private static List<Integer> alternate(List<Integer> numbers) {
        var even = new ArrayDeque<Integer>();
        var odd = new ArrayDeque<Integer>();
        for (int number : numbers) (number % 2 == 0 ? even : odd).add(number);
        var result = new ArrayList<Integer>(numbers.size());
        while (!even.isEmpty() || !odd.isEmpty()) {
            if (!even.isEmpty()) result.add(even.remove());
            if (!odd.isEmpty()) result.add(odd.remove());
        }
        return result;
    }
}
