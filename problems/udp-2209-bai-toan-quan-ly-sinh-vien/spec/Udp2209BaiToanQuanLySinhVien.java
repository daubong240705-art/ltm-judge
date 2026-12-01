package samples;

import judge.ProblemSpec;
import UDP.Student;
import java.util.*;

public final class Udp2209BaiToanQuanLySinhVien implements ProblemSpec {
    public TestData generate(Random random) {
        byte[] request = new byte[8];
        random.nextBytes(request);
        return new TestData(Map.of("request", request, "input", new Student("SV" + random.nextInt(1, 900), "K1", "ngUYEn van tuAN NAM", "")));
    }
    public ExpectedData expected(TestData test) {
        return new ExpectedData(Map.of("result", solve((Student) test.bindings().get("input"))));
    }
    static Student solve(Student value) {
        String normalized = titles(value.name);
        String[] words = normalized.toLowerCase(Locale.ROOT).split(" ");
        var email = new StringBuilder(words[words.length - 1]);
        for (int index = 0; index < words.length - 1; index++) email.append(words[index].charAt(0));
        return new Student(value.id, value.code, normalized, email + "@ptit.edu.vn");
    }
    static String title(String word) {
        return word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT);
    }
    static String titles(String text) {
        return Arrays.stream(text.strip().split("\\s+")).map(Udp2209BaiToanQuanLySinhVien::title).collect(java.util.stream.Collectors.joining(" "));
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Student left && expected instanceof Student right && Objects.equals(left.id, right.id) && Objects.equals(left.code, right.code) && Objects.equals(left.name, right.name) && Objects.equals(left.email, right.email);
    }
}
