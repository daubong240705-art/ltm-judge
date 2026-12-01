package samples;

import judge.ProblemSpec;
import TCP.Customer;
import java.util.*;

public final class ExternalCustomerFormat implements ProblemSpec {
    static final String[] FAMILY = {"nguyen", "tran", "le", "pham", "hoang", "vu", "dang", "bui"};
    static final String[] MIDDLE = {"van", "thi", "duc", "minh", "thu", "hai", "ngoc", "quang"};
    static final String[] GIVEN = {"duong", "anh", "binh", "chi", "hung", "lan", "nam", "trang"};
    public TestData generate(Random random) {
        var words = new ArrayList<String>();
        words.add(FAMILY[random.nextInt(FAMILY.length)]);
        for (int i = random.nextInt(1, 3); i > 0; i--) words.add(MIDDLE[random.nextInt(MIDDLE.length)]);
        words.add(GIVEN[random.nextInt(GIVEN.length)]);
        int month = random.nextInt(1, 13), dayOfMonth;
        do dayOfMonth = random.nextInt(1, 29); while (dayOfMonth == month);
        String dob = String.format("%02d-%02d-%04d", month, dayOfMonth, random.nextInt(1990, 2011));
        return new TestData(Map.of("input", new Customer(random.nextInt(1000, 10000), "KH" + random.nextInt(100, 1000), String.join(" ", words), dob, "")));
    }
    public ExpectedData expected(TestData test) {
        var v = (Customer) test.bindings().get("input");
        String[] w = v.name.trim().toLowerCase().split("\\s+");
        var name = new StringBuilder(w[w.length - 1].toUpperCase()).append(",");
        var user = new StringBuilder();
        for (int i = 0; i < w.length - 1; i++) {
            name.append(' ').append(Character.toUpperCase(w[i].charAt(0))).append(w[i].substring(1));
            user.append(w[i].charAt(0));
        }
        user.append(w[w.length - 1]);
        String[] d = v.dayOfBirth.split("-");
        return new ExpectedData(Map.of("result", new Customer(v.id, v.code, name.toString(), d[1] + "/" + d[0] + "/" + d[2], user.toString())));
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Customer a && expected instanceof Customer e && a.id == e.id && Objects.equals(a.code, e.code)
            && Objects.equals(a.name, e.name) && Objects.equals(a.dayOfBirth, e.dayOfBirth) && Objects.equals(a.userName, e.userName);
    }
}
