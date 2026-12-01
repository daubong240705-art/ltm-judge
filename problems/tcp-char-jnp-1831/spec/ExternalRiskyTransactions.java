package samples;

import judge.ProblemSpec;
import java.util.*;

public final class ExternalRiskyTransactions implements ProblemSpec {
    static final String[] ACTIONS = {"PAY", "WITHDRAW", "TRANSFER", "TOPUP"};
    public TestData generate(Random random) {
        int lines = random.nextInt(3, 9);
        var parts = new ArrayList<String>();
        boolean risky = false;
        for (int i = 0; i < lines; i++) {
            int risk = random.nextInt(4) == 0 ? 70 : random.nextInt(0, 101);
            int cents = random.nextInt(3) == 0 ? random.nextInt(500000, 1000001) : random.nextInt(1000, 500000);
            if (i == 0) { risk = 70; }
            if (i == 1) { risk = random.nextInt(0, 60); cents = random.nextInt(500000, 900001); }
            if (risk >= 70 || cents >= 500000) risky = true;
            parts.add(String.format(Locale.US, "U%d action=%s risk=%d amount=%d.%02d",
                    300 + i, ACTIONS[random.nextInt(ACTIONS.length)], risk, cents / 100, cents % 100));
        }
        return new TestData(Map.of("data", String.join("||", parts)));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("data"))));
    }
    static String solve(String data) {
        var ids = new ArrayList<String>();
        double total = 0;
        for (String line : data.split("\\|\\|")) {
            String[] fields = line.trim().split("\\s+");
            int risk = 0; double amount = 0;
            for (String field : fields) {
                if (field.startsWith("risk=")) risk = Integer.parseInt(field.substring(5));
                if (field.startsWith("amount=")) amount = Double.parseDouble(field.substring(7));
            }
            if (risk >= 70 || amount >= 5000) { ids.add(fields[0]); total += amount; }
        }
        return String.format(Locale.US, "count=%d;ids=%s;amount=%.2f", ids.size(), String.join(",", ids), total);
    }
}
