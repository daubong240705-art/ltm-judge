package judge;

import java.util.*;
import vn.medianews.ProductY;

final class SoapProductSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        var data = new ProductY();
        data.setPrice(random.nextInt(100, 120000) / 100f);
        data.setTaxRate(random.nextInt(1, 25));
        data.setDiscount(random.nextInt(1, 30));
        return new TestData(Map.of("input", data));
    }

    @Override public ExpectedData expected(TestData input) {
        Object data = input.bindings().get("input");
        var product = (ProductY) data;
        var output = new ProductY();
        output.setPrice(product.getPrice());
        output.setTaxRate(product.getTaxRate());
        output.setDiscount(product.getDiscount());
        output.setFinalPrice((float) (product.getPrice() * (1 + product.getTaxRate() / 100.0) * (1 - product.getDiscount() / 100.0)));
        return result(output);
    }

    private static ExpectedData result(Object value) { return new ExpectedData(Map.of("result", value)); }

    @Override public Set<String> checkers() { return Set.of("product"); }
    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof ProductY submitted)) return false;
        var wanted = (ProductY) expected;
        return wanted.getPrice() == submitted.getPrice() && wanted.getTaxRate() == submitted.getTaxRate()
                && wanted.getDiscount() == submitted.getDiscount()
                && Math.abs(wanted.getFinalPrice() - submitted.getFinalPrice()) <= 0.001;
    }
}
