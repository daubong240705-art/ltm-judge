package samples;

import judge.ProblemSpec;
import java.util.*;

public final class RestoreProduct implements ProblemSpec {
    public TestData generate(Random random) {
        byte[] request = new byte[8];
        random.nextBytes(request);
        return new TestData(Map.of("requestId", request, "product", new UDP.Product("ID" + random.nextInt(1000),
                "P" + random.nextInt(1000), "T" + random.nextInt(1000) + " thinkpad lenovo", random.nextInt(100, 10000))));
    }
    public ExpectedData expected(TestData input) {
        UDP.Product product = (UDP.Product) input.bindings().get("product");
        int first = product.name.indexOf(' '), last = product.name.lastIndexOf(' ');
        String name = product.name.substring(last + 1) + product.name.substring(first, last + 1) + product.name.substring(0, first);
        int remaining = product.quantity, reversed = 0;
        while (remaining != 0) { reversed = reversed * 10 + remaining % 10; remaining /= 10; }
        return new ExpectedData(Map.of("updatedProduct", new UDP.Product(product.id, product.code, name, reversed)));
    }
}
