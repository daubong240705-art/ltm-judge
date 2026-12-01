package samples;

import judge.ProblemSpec;
import java.util.*;

public final class ExternalTopBigrams implements ProblemSpec {
    static final String[] WORDS = {"payment", "ticket", "refund", "order", "status", "user", "account", "login"};
    static final String[] PUNCT = {"", "", "", ",", ".", "!", "?"};
    public TestData generate(Random random) {
        int count = random.nextInt(5, 16);
        var words = new ArrayList<String>();
        for (int i = 0; i < count; i++) {
            String word = WORDS[random.nextInt(4 + random.nextInt(WORDS.length - 3))];
            if (i == 1 || random.nextInt(4) == 0) word = Character.toUpperCase(word.charAt(0)) + word.substring(1);
            words.add(word + PUNCT[random.nextInt(PUNCT.length)]);
        }
        return new TestData(Map.of("data", String.join(" ", words)));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("data"))));
    }
    static String solve(String data) {
        String[] words = data.toLowerCase().replaceAll("[^a-z0-9 ]", "").trim().split("\\s+");
        var counts = new TreeMap<String, Integer>();
        for (int i = 0; i + 1 < words.length; i++) counts.merge(words[i] + "_" + words[i + 1], 1, Integer::sum);
        var entries = new ArrayList<>(counts.entrySet());
        entries.sort((a, b) -> b.getValue().equals(a.getValue()) ? a.getKey().compareTo(b.getKey()) : b.getValue() - a.getValue());
        var parts = new ArrayList<String>();
        for (int i = 0; i < Math.min(3, entries.size()); i++) parts.add(entries.get(i).getKey() + "=" + entries.get(i).getValue());
        return String.join("|", parts);
    }
}
