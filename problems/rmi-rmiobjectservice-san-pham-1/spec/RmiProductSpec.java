package judge;

import java.util.*;
import RMI.Product;

final class RmiProductSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        var data = new Product("P" + random.nextInt(10000), "ptit-" + random.nextInt(10000), random.nextInt(1, 100000) / 100.0, 0);
        return new TestData(Map.of("input", data));
    }

    @Override public ExpectedData expected(TestData input) {
        Object data = input.bindings().get("input");
        var product = (Product) data;
        return result(new Product(product.getId(), product.getCode().toUpperCase(Locale.ROOT), product.getImportPrice(), product.getImportPrice() * 1.2));
    }

    private static ExpectedData result(Object value) { return new ExpectedData(Map.of("result", value)); }

    @Override public Set<String> checkers() { return Set.of("product"); }
    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof Product submitted)) return false;
        var wanted = (Product) expected;
        return Objects.equals(wanted.getId(), submitted.getId()) && Objects.equals(wanted.getCode(), submitted.getCode())
                && wanted.getImportPrice() == submitted.getImportPrice()
                && Math.abs(wanted.getExportPrice() - submitted.getExportPrice()) <= 1e-9;
    }
}
