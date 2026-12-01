package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Tcp1606TenMienDung implements ProblemSpec {
    public TestData generate(Random random) {
        String domains = "z" + random.nextInt(1000) + ".edu, ptit.vn, abc.edu.vn, a.edu";
        return new TestData(Map.of("domains", domains));
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData test) {
        var domains = (String) test.bindings().get("domains");
        var result = solve(domains);
        return new ExpectedData(Map.of("result", result.result()));
    }
    record Result(String result) {}
    static Result solve(String domains) {
        var selected = Arrays.stream(domains.split(",")).map(String::trim).filter(domain -> domain.endsWith(".edu"));
        return new Result(selected.collect(java.util.stream.Collectors.joining(", ")));
    }
}
