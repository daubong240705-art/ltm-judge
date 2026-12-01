package judge;

import java.util.*;

final class MinimumCoins implements ProblemSpec {
    @Override public TestData generate(Random random) {
        return new TestData(Map.of("input", random.nextInt(1, 250)));
    }

    @Override public ExpectedData expected(TestData test) {
        Object input = test.bindings().get("input");
        int amount = (Integer) input;
        int[] best = new int[amount + 1];
        int[] choice = new int[amount + 1];
        for (int total = 1; total <= amount; total++) {
            best[total] = total + 1;
            for (int coin : new int[]{10, 5, 2, 1}) {
                if (coin <= total && best[total - coin] + 1 < best[total]) {
                    best[total] = best[total - coin] + 1;
                    choice[total] = coin;
                }
            }
        }
        var coins = new StringJoiner(",");
        for (int remaining = amount; remaining > 0; remaining -= choice[remaining]) coins.add(Integer.toString(choice[remaining]));
        String result = best[amount] + "; " + coins;
        return new ExpectedData(Map.of("result", result));
    }
}
