package judge;

import java.util.*;

final class JsonParitySpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        var fields = new ArrayList<>(List.of("name", "age", "city", "country", "score", "group"));
        Collections.shuffle(fields, random);
        var data = new LinkedHashMap<String, Object>();
        for (String field : fields.subList(0, random.nextInt(3, fields.size() + 1))) {
            data.put(field, field.equals("age") || field.equals("score") ? random.nextInt(100)
                    : "value" + random.nextInt(1000) + ", item" + random.nextInt(1000));
        }
        String input = Json.write(data);
        return new TestData(Map.of("input", input));
    }

    @Override public ExpectedData expected(TestData test) {
        String input = (String) test.bindings().get("input");
        var groups = List.of(new StringJoiner(", "), new StringJoiner(", "));
        int index = 0;
        for (var entry : ((Map<?, ?>) Json.parse(input)).entrySet()) {
            groups.get(index++ % 2).add(entry.getKey() + ": " + entry.getValue());
        }
        String result = groups.getFirst() + "; " + groups.getLast();
        return new ExpectedData(Map.of("result", result));
    }
}
