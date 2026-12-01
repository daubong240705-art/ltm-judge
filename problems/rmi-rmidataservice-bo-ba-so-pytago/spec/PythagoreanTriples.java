package judge;

import java.util.*;

final class PythagoreanTriples implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("input", random.nextInt(1, 55)));
    }

    @Override public ExpectedData expected(TestData test) {
        Object input = test.bindings().get("input");
        var result = new ArrayList<List<Integer>>();
        int limit = (Integer) input;
        for (int first = 1; first < limit; first++) {
            for (int second = first + 1; second < limit; second++) {
                int square = first * first + second * second;
                int third = (int) Math.sqrt(square);
                if (third <= limit && third * third == square) result.add(List.of(first, second, third));
            }
        }
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() { return Set.of("distinctUnordered"); }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (!checkers().contains(name)) throw new IllegalArgumentException(name);
        if (!(actual instanceof List<?> submitted) || !(expected instanceof List<?> triples)) return false;
        return submitted.size() == triples.size() && new HashSet<>(submitted).equals(new HashSet<>(triples));
    }
}
