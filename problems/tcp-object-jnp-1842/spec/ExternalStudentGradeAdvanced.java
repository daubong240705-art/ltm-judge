package samples;

import judge.ProblemSpec;
import TCP.Student;
import java.util.*;

public final class ExternalStudentGradeAdvanced implements ProblemSpec {
    static final int[] BOUNDS = {370, 340, 300, 250, 200};
    static final String CHARS = "abcdefghijklmnopqrstuvwxyz0123456789";
    static boolean isBound(int g) { for (int b : BOUNDS) if (b == g) return true; return false; }
    public TestData generate(Random random) {
        int g;
        do g = random.nextInt(50, 401); while (isBound(g));
        var code = new StringBuilder("sv");
        for (int i = 0; i < 3; i++) {
            code.append(random.nextBoolean() ? '-' : random.nextBoolean() ? '_' : '.');
            for (int k = random.nextInt(2, 4); k > 0; k--) code.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return new TestData(Map.of("input", new Student(random.nextInt(1000, 10000), code.toString(), "", g / 100f)));
    }
    public ExpectedData expected(TestData test) {
        var v = (Student) test.bindings().get("input");
        double gpa = v.gpa;
        String letter = gpa >= 3.7 ? "A" : gpa >= 3.4 ? "B+" : gpa >= 3.0 ? "B" : gpa >= 2.5 ? "C+" : gpa >= 2.0 ? "C" : "F";
        return new ExpectedData(Map.of("result", new Student(v.id, v.code.toUpperCase().replaceAll("[^A-Z0-9]", ""), letter, v.gpa)));
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Student a && expected instanceof Student e && a.id == e.id && Objects.equals(a.code, e.code)
            && Objects.equals(a.gpaLetter, e.gpaLetter) && Float.compare(a.gpa, e.gpa) == 0;
    }
}
