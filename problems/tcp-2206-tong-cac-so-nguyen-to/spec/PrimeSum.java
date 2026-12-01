package samples;

import judge.ProblemSpec;
import java.util.*;

public final class PrimeSum implements ProblemSpec {
    public TestData generate(Random random) {
        List<Integer> numbers = new ArrayList<>();
        numbers.add(11);
        for (int index = 1; index < 8; index++) numbers.add(random.nextInt(10, 100));
        String csv = String.join(",", numbers.stream().map(Object::toString).toList());
        return new TestData(Map.of("numbers", csv, "inputBytes", csv.length()));
    }
    public ExpectedData expected(TestData input) {
        int sum = Arrays.stream(((String) input.bindings().get("numbers")).split(","))
                .mapToInt(Integer::parseInt).filter(number -> java.math.BigInteger.valueOf(number).isProbablePrime(100)).sum();
        return new ExpectedData(Map.of("sum", Integer.toString(sum)));
    }
    public Set<String> layouts() { return Set.of("unsignedDecimal"); }
    public Object layout(String name, String text) {
        if (!text.matches("[0-9]+")) throw new IllegalArgumentException();
        return text;
    }
}
