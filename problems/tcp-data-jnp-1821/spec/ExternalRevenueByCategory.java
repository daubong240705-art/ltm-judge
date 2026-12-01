package samples;

import judge.ProblemSpec;
import java.util.*;

public final class ExternalRevenueByCategory implements ProblemSpec {
    static final String[] CATEGORIES = {"BOOK", "FOOD", "GAME", "MUSIC", "TOY", "SPORT"};
    public TestData generate(Random random) {
        int n = random.nextInt(4, 16);
        var categories = new ArrayList<String>(); var amounts = new ArrayList<Double>(); var quantities = new ArrayList<Integer>();
        for (int i = 0; i < n; i++) {
            categories.add(CATEGORIES[random.nextInt(CATEGORIES.length)]);
            amounts.add(random.nextInt(500, 50001) / 100.0);
            quantities.add(random.nextInt(1, 11));
        }
        if (!tricky(categories, amounts, quantities)) return generate(random);
        return new TestData(Map.of("n", n, "categories", categories, "amounts", amounts, "quantities", quantities));
    }
    static boolean tricky(List<String> c, List<Double> a, List<Integer> q) {
        var count = new TreeMap<String, Integer>();
        for (String x : c) count.merge(x, 1, Integer::sum);
        String byCount = null; for (var e : count.entrySet()) if (byCount == null || e.getValue() > count.get(byCount)) byCount = e.getKey();
        String best = solve(c, a, q).split(";")[0].substring("category=".length());
        return !best.equals(byCount);
    }
    @SuppressWarnings("unchecked")
    public ExpectedData expected(TestData input) {
        var b = input.bindings();
        return new ExpectedData(Map.of("result", solve((List<String>) b.get("categories"), (List<Double>) b.get("amounts"), (List<Integer>) b.get("quantities"))));
    }
    static String solve(List<String> categories, List<Double> amounts, List<Integer> quantities) {
        var byCategory = new TreeMap<String, Double>();
        double total = 0;
        for (int i = 0; i < categories.size(); i++) {
            double revenue = amounts.get(i) * quantities.get(i);
            total += revenue;
            byCategory.merge(categories.get(i), revenue, Double::sum);
        }
        String best = null;
        for (var e : byCategory.entrySet()) if (best == null || e.getValue() > byCategory.get(best)) best = e.getKey();
        return String.format(Locale.US, "category=%s;total=%.2f;records=%d", best, total, categories.size());
    }
}
