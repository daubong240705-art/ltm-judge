package judge;

import java.util.*;
import RMI.ProductX;

final class RmiProductXSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String id = "P" + random.nextInt(10000);
        return new TestData(Map.of("input", new ProductX(id, "SKU" + random.nextInt(10000), "KM" + random.nextInt(1, 10) + "X" + random.nextInt(1000) + "Z", 0)));
    }

    @Override public ExpectedData expected(TestData data) {
        var input = (ProductX) data.bindings().get("input");
        var result = new ProductX(input.getId(), input.getCode(), input.getDiscountCode(), input.getDiscount());
        int discount = input.getDiscountCode().chars().filter(Character::isDigit).map(Character::getNumericValue).sum();
        result.setDiscount(discount);
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() { return Set.of("object"); }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof ProductX submitted)) return false;
        var wanted = (ProductX) expected;
        return Objects.equals(submitted.getId(), wanted.getId())
                && Objects.equals(submitted.getCode(), wanted.getCode())
                && Objects.equals(submitted.getDiscountCode(), wanted.getDiscountCode())
                && submitted.getDiscount() == wanted.getDiscount();
    }
}
