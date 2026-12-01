package judge;

import java.util.*;

public interface ProblemSpec {
    TestData generate(Random random);
    ExpectedData expected(TestData input);

    default Object layout(String name, String text) { throw new IllegalArgumentException(name); }
    default boolean check(String name, Object actual, Object expected) { throw new IllegalArgumentException(name); }
    default Set<String> checkers() { return Set.of(); }
    default Set<String> layouts() { return Set.of(); }

    static Map<String,Object> copy(Map<String,Object> bindings) {
        Map<String,Object> copy = new HashMap<>();
        bindings.forEach((key, value) -> copy.put(key, value instanceof byte[] bytes ? bytes.clone()
                : value instanceof int[] integers ? integers.clone()
                : value instanceof List<?> list ? List.copyOf(list) : value));
        return Map.copyOf(copy);
    }
    record TestData(Map<String,Object> bindings) {
        public TestData { bindings = copy(bindings); }
        @Override public Map<String,Object> bindings() { return copy(bindings); }
    }
    record ExpectedData(Map<String,Object> bindings) {
        public ExpectedData { bindings = copy(bindings); }
        @Override public Map<String,Object> bindings() { return copy(bindings); }
    }
}
