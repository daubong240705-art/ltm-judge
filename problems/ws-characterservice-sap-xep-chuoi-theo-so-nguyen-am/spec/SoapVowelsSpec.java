package judge;

import java.util.*;

final class SoapVowelsSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        var data = new ArrayList<>(List.of("aa", "b", "io", "c", "ex", "za"));
        for (int index = 0, count = random.nextInt(2, 12); index < count; index++) {
            var word = new StringBuilder();
            random.ints(random.nextInt(2, 12), 'a', 'z' + 1).forEach(word::appendCodePoint);
            data.add(word.toString());
        }
        return new TestData(Map.of("input", data));
    }

    @Override public ExpectedData expected(TestData input) {
        Object data = input.bindings().get("input");
        var list = (List<?>) data;
        var output = new ArrayList<String>();
        int max = list.stream().map(String.class::cast).mapToInt(String::length).max().orElse(0);
        for (int count = 0; count <= max; count++) {
            for (Object item : list) {
                String word = (String) item;
                if (word.length() - word.replaceAll("[aeiouAEIOU]", "").length() == count) output.add(word);
            }
        }
        return result(output);
    }

    private static ExpectedData result(Object value) { return new ExpectedData(Map.of("result", value)); }
}
