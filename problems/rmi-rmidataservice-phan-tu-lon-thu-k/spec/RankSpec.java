package judge;

import java.util.*;

final class RankSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        int size = random.nextInt(5, 18), rank = random.nextInt(2, size);
        var sequence = new StringJoiner(", ");
        random.ints(-99, 100).distinct().limit(size).forEach(value -> sequence.add(Integer.toString(value)));
        var data = sequence + "; " + rank;
        return new TestData(Map.of("input", data));
    }

    @Override public ExpectedData expected(TestData input) {
        Object data = input.bindings().get("input");
        String[] parts = ((String) data).split("; ");
        int[] values = Arrays.stream(parts[0].split(", ")).mapToInt(Integer::parseInt).sorted().toArray();
        return result(values[values.length - Integer.parseInt(parts[1])]);
    }

    private static ExpectedData result(Object value) { return new ExpectedData(Map.of("result", value)); }
}
