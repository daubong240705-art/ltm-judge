package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp2207MaHoaCaesar implements ProblemSpec {
    public TestData generate(Random random) {
        int shift = random.nextInt(1, 13);
        String ciphertext = "Abc XYZ! " + random.nextInt(100);
        return new TestData(Map.of("ciphertext", ciphertext, "shift", shift));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        var ciphertext = (String) input.bindings().get("ciphertext");
        var shift = (Integer) input.bindings().get("shift");
        var result = solve(ciphertext, shift);
        return new ExpectedData(Map.of("plaintext", result.plaintext()));
    }
    record Result(String plaintext) {}
    static Result solve(String ciphertext, int shift) {
        var decoded = new StringBuilder();
        for (char value : ciphertext.toCharArray()) {
            char base = value >= 'A' && value <= 'Z' ? 'A' : value >= 'a' && value <= 'z' ? 'a' : 0;
            decoded.append(base == 0 ? value : (char) (base + Math.floorMod(value - base - shift, 26)));
        }
        return new Result(decoded.toString());
    }
}
