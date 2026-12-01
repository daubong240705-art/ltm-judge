package samples;

import judge.ProblemSpec;
import TCP.Address;
import java.util.*;

public final class Tcp809DiaChiKhachHang implements ProblemSpec {
    public TestData generate(Random random) {
        return new TestData(Map.of("input", new Address(random.nextInt(1, 900), "DC", "123   nGuYEN!!! van cu", "Hanoi", "abc123-" + random.nextInt(100, 1000))));
    }
    public ExpectedData expected(TestData test) {
        return new ExpectedData(Map.of("result", solve((Address) test.bindings().get("input"))));
    }
    static Address solve(Address value) {
        String address = titles(value.addressLine.replaceAll("[^\\p{L}\\p{N}\\s]", ""));
        return new Address(value.id, value.code, address, value.city, value.postalCode.replaceAll("[^0-9-]", ""));
    }
    static String title(String word) {
        return word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT);
    }
    static String titles(String text) {
        return Arrays.stream(text.strip().split("\\s+")).map(Tcp809DiaChiKhachHang::title).collect(java.util.stream.Collectors.joining(" "));
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Address left && expected instanceof Address right && Objects.equals(left.id, right.id) && Objects.equals(left.code, right.code) && Objects.equals(left.addressLine, right.addressLine) && Objects.equals(left.city, right.city) && Objects.equals(left.postalCode, right.postalCode);
    }
}
