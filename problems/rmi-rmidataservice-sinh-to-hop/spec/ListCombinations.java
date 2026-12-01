package judge;

import java.util.*;

final class ListCombinations implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("input", combinationsInput(random)));
    }

    @Override public ExpectedData expected(TestData test) {
        Object input = test.bindings().get("input");
        var result = new ArrayList<List<Integer>>();
        String[] parts = ((String) input).split(";");
        int[] values = numbers(parts[0]);
        int size = Integer.parseInt(parts[1].trim());
        collect(values, size, 0, new ArrayList<>(), result);
        return new ExpectedData(Map.of("result", result));
    }

    private static int[] numbers(String csv) {
        return Arrays.stream(csv.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }

    private static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }

    private static String combinationsInput(Random random) {
        int size = random.nextInt(1, 7);
        var values = new LinkedHashSet<Integer>();
        while (values.size() < size) values.add(random.nextInt(-10, 11));
        return csv(values.stream().mapToInt(Integer::intValue).toArray()) + "; " + random.nextInt(1, size + 1);
    }

    private static void collect(int[] values, int size, int start, List<Integer> selected, List<List<Integer>> result) {
        if (selected.size() == size) {
            result.add(List.copyOf(selected));
            return;
        }
        for (int index = start; index <= values.length - (size - selected.size()); index++) {
            selected.add(values[index]);
            collect(values, size, index + 1, selected, result);
            selected.removeLast();
        }
    }
}
