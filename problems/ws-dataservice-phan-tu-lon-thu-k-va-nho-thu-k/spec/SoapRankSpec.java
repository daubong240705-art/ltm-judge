package judge;

import java.util.*;

final class SoapRankSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        int size = random.nextInt(6, 21);
        var data = new ArrayList<Integer>();
        data.add(random.nextInt(2, size / 2 + 1));
        random.ints(-100, 101).distinct().limit(size).forEach(data::add);
        return new TestData(Map.of("input", data));
    }

    @Override public ExpectedData expected(TestData input) {
        Object data = input.bindings().get("input");
        var list = (List<?>) data;
        int rank = (Integer) list.getFirst();
        var sorted = list.stream().skip(1).mapToInt(Integer.class::cast).sorted().toArray();
        return result(List.of(sorted[sorted.length - rank], sorted[rank - 1]));
    }

    private static ExpectedData result(Object value) { return new ExpectedData(Map.of("result", value)); }
}
