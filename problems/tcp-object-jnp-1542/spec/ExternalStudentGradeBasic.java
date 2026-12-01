package samples;

import judge.ProblemSpec;
import TCP.Student;
import java.util.*;

public final class ExternalStudentGradeBasic implements ProblemSpec {
    static final int[] BOUNDS = {360, 320, 250, 200};
    static boolean isBound(int g) { for (int b : BOUNDS) if (b == g) return true; return false; }
    public TestData generate(Random random) {
        int g;
        do g = random.nextInt(50, 401); while (isBound(g));
        String code = "sv" + Long.toString(random.nextLong(1679616, 60466176), 36);
        return new TestData(Map.of("input", new Student(random.nextInt(1000, 10000), code, "", g / 100f)));
    }
    public ExpectedData expected(TestData test) {
        var v = (Student) test.bindings().get("input");
        double gpa = v.gpa;
        String letter = gpa >= 3.6 ? "A" : gpa >= 3.2 ? "B" : gpa >= 2.5 ? "C" : gpa >= 2.0 ? "D" : "F";
        return new ExpectedData(Map.of("result", new Student(v.id, v.code.toUpperCase(), letter, v.gpa)));
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Student a && expected instanceof Student e && a.id == e.id && Objects.equals(a.code, e.code)
            && Objects.equals(a.gpaLetter, e.gpaLetter) && Float.compare(a.gpa, e.gpa) == 0;
    }
}
