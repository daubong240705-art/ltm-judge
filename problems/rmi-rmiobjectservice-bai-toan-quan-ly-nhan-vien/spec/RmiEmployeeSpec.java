package judge;

import java.util.*;
import RMI.Employee;

final class RmiEmployeeSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String id = "E" + random.nextInt(10000);
        return new TestData(Map.of("input", new Employee(id, List.of("Nguyen Van Nam", "Tran Thi Hoa", "Le Minh").get(random.nextInt(3)), random.nextInt(100000, 2500000) / 100.0, random.nextInt(1, 51))));
    }

    @Override public ExpectedData expected(TestData data) {
        var input = (Employee) data.bindings().get("input");
        var result = new Employee(input.getId(), input.getName(), input.getBaseSalary(), input.getExperienceYears());
        int years = input.getExperienceYears();
        int digits = Integer.toString(years).chars().map(Character::getNumericValue).sum();
        int divisors = 0;
        for (int divisor = 1; divisor * divisor <= years; divisor++) {
            if (years % divisor == 0) divisors += divisor * divisor == years ? 1 : 2;
        }
        result.setFinalSalary(input.getBaseSalary() * (1 + (years + digits + divisors) / 100.0));
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() { return Set.of("object"); }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof Employee submitted)) return false;
        var wanted = (Employee) expected;
        return Objects.equals(submitted.getId(), wanted.getId())
                && Objects.equals(submitted.getName(), wanted.getName())
                && submitted.getBaseSalary() == wanted.getBaseSalary()
                && Math.abs(submitted.getFinalSalary() - wanted.getFinalSalary()) <= 1e-9
                && submitted.getExperienceYears() == wanted.getExperienceYears();
    }
}
