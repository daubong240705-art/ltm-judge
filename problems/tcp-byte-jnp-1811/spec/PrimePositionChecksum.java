package samples;

import java.util.Map;
import java.util.Random;
import java.util.StringJoiner;
import judge.ProblemSpec;
public final class PrimePositionChecksum implements ProblemSpec {
    @Override
    public TestData generate(Random random) {
        var values = new StringJoiner(",");
        boolean large = random.nextBoolean();
        int length = large ? random.nextInt(2500, 2701) : random.nextInt(4, 65);
        for (int index = 0; index < length; index++) {
            values.add(Integer.toString(random.nextInt(large ? 192 : 0, 256)));
        }
        return new TestData(Map.of("input", values.toString()));
    }

    @Override
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("input"))));
    }

    static String solve(String input) {
        String[] values = input.split(",");
        int primeSum = 0;
        int xor = 0;
        for (int index = 0; index < values.length; index++) {
            int value = Integer.parseInt(values[index]);
            if (isPrime(index + 1)) primeSum = (primeSum + value) & 0xffff;
            xor ^= value;
        }
        return "primeSum=" + primeSum + ";xor=" + xor;
    }

    static boolean isPrime(int position) {
        if (position < 2) return false;
        for (int divisor = 2; divisor * divisor <= position; divisor++) {
            if (position % divisor == 0) return false;
        }
        return true;
    }
}
