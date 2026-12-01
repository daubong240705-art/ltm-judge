package judge;

import java.util.*;
import RMI.Student;

final class RmiStudentSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String id = "S" + random.nextInt(10000);
        return new TestData(Map.of("input", new Student(id, List.of("  nguYEn  van tAi  tUAN  ", "TRan thi  hOa", "  le  mINh").get(random.nextInt(3)), random.nextInt(1998, 2027))));
    }

    @Override public ExpectedData expected(TestData data) {
        var input = (Student) data.bindings().get("input");
        var result = new Student(input.getId(), input.getName(), input.getEnrollmentYear());
        String[] names = input.getName().strip().split("\\s+");
        int last = names.length - 1;
        var initials = new StringBuilder();
        for (int index = 0; index < last; index++) {
            char initial = Character.toUpperCase(names[index].charAt(0));
            initials.append(initial);
            names[index] = initial + names[index].substring(1).toLowerCase(Locale.ROOT);
        }
        names[last] = names[last].toUpperCase(Locale.ROOT);
        result.setName(String.join(" ", names));
        result.setCode(String.format(Locale.ROOT, "B%02d%s_%s", input.getEnrollmentYear() % 100, names[last], initials));
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() { return Set.of("object"); }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof Student submitted)) return false;
        var wanted = (Student) expected;
        return Objects.equals(submitted.getId(), wanted.getId())
                && Objects.equals(submitted.getName(), wanted.getName())
                && submitted.getEnrollmentYear() == wanted.getEnrollmentYear()
                && Objects.equals(submitted.getCode(), wanted.getCode());
    }
}
