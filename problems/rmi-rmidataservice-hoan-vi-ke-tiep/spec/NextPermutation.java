package judge;

import java.util.*;

final class NextPermutation implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("input", csv(random.ints(random.nextInt(1, 13), -10, 11).toArray())));
    }

    @Override public ExpectedData expected(TestData test) {
        Object input = test.bindings().get("input");
        int[] values = numbers((String) input);
        int pivot = values.length - 2;
        while (pivot >= 0 && values[pivot] >= values[pivot + 1]) pivot--;
        if (pivot >= 0) {
            int successor = values.length - 1;
            while (values[successor] <= values[pivot]) successor--;
            int value = values[pivot];
            values[pivot] = values[successor];
            values[successor] = value;
        }
        Arrays.sort(values, pivot + 1, values.length);
        String result = csv(values);
        return new ExpectedData(Map.of("result", result));
    }

    private static int[] numbers(String csv) {
        return Arrays.stream(csv.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }

    private static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
