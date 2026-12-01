package samples;

import judge.ProblemSpec;
import java.util.*;

public final class ExternalMaskLog implements ProblemSpec {
    static final String[] USERS = {"an", "binh", "cuong", "dung", "hoa", "lan", "minh", "nga"};
    static final String[] ACTIONS = {"login", "logout", "shipping", "payment", "refund", "update"};
    static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz";
    static final String ALNUM = LETTERS + "23456789";
    public TestData generate(Random random) {
        int lines = random.nextInt(2, 6);
        var parts = new ArrayList<String>();
        for (int i = 0; i < lines; i++) {
            String user = USERS[random.nextInt(USERS.length)];
            var line = new StringBuilder(random.nextBoolean() ? "INFO" : "WARN").append(" user=").append(user);
            if (random.nextInt(4) != 0) line.append(" email=").append(user).append(random.nextInt(100)).append("@example.com");
            if (random.nextInt(4) != 0) {
                line.append(" phone=0");
                for (int d = 0; d < 9; d++) line.append(random.nextInt(10));
            }
            if (i == 0 || random.nextInt(4) != 0) {
                line.append(" token=").append(LETTERS.charAt(random.nextInt(LETTERS.length())));
                for (int d = 0; d < 9; d++) line.append(ALNUM.charAt(random.nextInt(ALNUM.length())));
            }
            line.append(" action=").append(ACTIONS[random.nextInt(ACTIONS.length)]);
            parts.add(line.toString());
        }
        return new TestData(Map.of("data", String.join("||", parts)));
    }
    public ExpectedData expected(TestData input) {
        return new ExpectedData(Map.of("result", solve((String) input.bindings().get("data"))));
    }
    static String solve(String data) {
        return data.replaceAll("token=[^\\s|]+", "token=[TOKEN]")
                   .replaceAll("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", "[EMAIL]")
                   .replaceAll("\\b0\\d{9}\\b", "[PHONE]");
    }
}
