package samples;

import judge.ProblemSpec;
import TCP.Student;
import java.util.*;

public final class Tcp2209SinhVien implements ProblemSpec {
    public TestData generate(Random random) {
        return new TestData(Map.of("input", new Student(random.nextInt(1, 900), "SV", "?", 2.1f + random.nextInt(8) / 10f)));
    }
    public ExpectedData expected(TestData test) {
        return new ExpectedData(Map.of("result", solve((Student) test.bindings().get("input"))));
    }
    static Student solve(Student value) {
        float gpa = value.gpa;
        String grade = gpa >= 3.7f ? "A" : gpa >= 3.0f ? "B" : gpa >= 2.0f ? "C" : gpa >= 1.0f ? "D" : "F";
        return new Student(value.id, value.code, grade, gpa);
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Student left && expected instanceof Student right && Objects.equals(left.id, right.id) && Objects.equals(left.code, right.code) && Objects.equals(left.gpaLetter, right.gpaLetter) && Objects.equals(left.gpa, right.gpa);
    }
}
