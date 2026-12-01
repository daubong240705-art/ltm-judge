package samples;

import judge.ProblemSpec;
import java.util.*;

public final class Discount implements ProblemSpec {
    public TestData generate(Random random) {
        int price = random.nextInt(100, 100000);
        return new TestData(Map.of("product", new TCP.Product(random.nextInt(1, 1000), 0, price + 0.75, "PTIT " + price)));
    }
    public ExpectedData expected(TestData input) {
        TCP.Product product = (TCP.Product) input.bindings().get("product");
        int sum = Long.toString((long) product.price).chars().map(digit -> digit - '0').sum();
        return new ExpectedData(Map.of("updatedProduct", new TCP.Product(product.id, sum, product.price, product.name)));
    }
}
