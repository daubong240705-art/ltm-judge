package samples;

import judge.ProblemSpec;
import UDP.Customer;
import java.util.*;

public final class Udp2209KhachHang implements ProblemSpec {
    public TestData generate(Random random) {
        byte[] request = new byte[8];
        random.nextBytes(request);
        return new TestData(Map.of("request", request, "input", new Customer("K" + random.nextInt(1, 900), "KH", "ngUYEn van hAi dUOnG", "10-" + (11 + random.nextInt(10)) + "-2012", "")));
    }
    public ExpectedData expected(TestData test) {
        return new ExpectedData(Map.of("result", solve((Customer) test.bindings().get("input"))));
    }
    static Customer solve(Customer value) {
        String[] words = value.name.strip().split("\\s+");
        String[] birthday = value.dayOfBirth.split("-");
        var user = new StringBuilder();
        for (int index = 0; index < words.length - 1; index++) user.append(words[index].charAt(0));
        String last = words[words.length - 1];
        user.append(last);
        String person = last.toUpperCase(Locale.ROOT) + ", " + titles(String.join(" ", Arrays.copyOf(words, words.length - 1)));
        return new Customer(value.id, value.code, person, birthday[1] + "/" + birthday[0] + "/" + birthday[2], user.toString().toLowerCase(Locale.ROOT));
    }
    static String title(String word) {
        return word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT);
    }
    static String titles(String text) {
        return Arrays.stream(text.strip().split("\\s+")).map(Udp2209KhachHang::title).collect(java.util.stream.Collectors.joining(" "));
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Customer left && expected instanceof Customer right && Objects.equals(left.id, right.id) && Objects.equals(left.code, right.code) && Objects.equals(left.name, right.name) && Objects.equals(left.dayOfBirth, right.dayOfBirth) && Objects.equals(left.userName, right.userName);
    }
}
