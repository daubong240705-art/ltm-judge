package samples;

import judge.ProblemSpec;
import UDP.Employee;
import java.util.*;

public final class Udp2209QuanLyThongTinNhanVien implements ProblemSpec {
    public TestData generate(Random random) {
        byte[] request = new byte[8];
        random.nextBytes(request);
        return new TestData(Map.of("request", request, "input", new Employee("NV" + random.nextInt(1, 900), "jOHn dOE", 100.0 * random.nextInt(10, 40), "2024-07-15")));
    }
    public ExpectedData expected(TestData test) {
        return new ExpectedData(Map.of("result", solve((Employee) test.bindings().get("input"))));
    }
    static Employee solve(Employee value) {
        String[] date = value.hireDate.split("-");
        int percent = date[0].chars().map(character -> character - '0').sum();
        double salary = value.salary + value.salary * percent / 100;
        return new Employee(value.id, titles(value.name), salary, date[2] + "/" + date[1] + "/" + date[0]);
    }
    static String title(String word) {
        return word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT);
    }
    static String titles(String text) {
        return Arrays.stream(text.strip().split("\\s+")).map(Udp2209QuanLyThongTinNhanVien::title).collect(java.util.stream.Collectors.joining(" "));
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Employee left && expected instanceof Employee right && Objects.equals(left.id, right.id) && Objects.equals(left.name, right.name) && Objects.equals(left.salary, right.salary) && Objects.equals(left.hireDate, right.hireDate);
    }
}
