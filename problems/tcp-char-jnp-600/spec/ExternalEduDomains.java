package judge;

import java.util.*;

final class ExternalEduDomains implements ProblemSpec {
    @Override public TestData generate(Random random) {
        var domains = new ArrayList<String>();
        for (String suffix : List.of(".edu", ".edu", ".com", ".edu.vn", ".io")) {
            domains.add(Long.toUnsignedString(random.nextLong(), 36) + suffix);
        }
        Collections.shuffle(domains, random);
        return new TestData(Map.of("domains", String.join(", ", domains)));
    }

    @Override public ExpectedData expected(TestData test) {
        String domains = (String) test.bindings().get("domains");
        var matcher = java.util.regex.Pattern.compile("[a-z0-9]+\\.edu(?=,|$)").matcher(domains);
        var matches = new ArrayList<String>();
        while (matcher.find()) matches.add(matcher.group());
        return new ExpectedData(Map.of("result", String.join(", ", matches)));
    }
}
