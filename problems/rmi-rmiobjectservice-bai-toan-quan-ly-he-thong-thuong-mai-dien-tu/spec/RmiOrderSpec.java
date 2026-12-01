package judge;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import RMI.Order;

final class RmiOrderSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String id = "O" + random.nextInt(10000);
        return new TestData(Map.of("input", new Order(id, "C" + random.nextInt(100000, 1000000), LocalDate.of(2023 + random.nextInt(4), random.nextInt(1, 13), random.nextInt(1, 29)).toString(), List.of("Express", "Standard", "Economy").get(random.nextInt(3)))));
    }

    @Override public ExpectedData expected(TestData data) {
        var input = (Order) data.bindings().get("input");
        var result = new Order(input.getId(), input.getCustomerCode(), input.getOrderDate(), input.getShippingType());
        String customer = input.getCustomerCode();
        result.setOrderCode(input.getShippingType().substring(0, 2).toUpperCase(Locale.ROOT)
                + customer.substring(customer.length() - 3)
                + LocalDate.parse(input.getOrderDate()).format(DateTimeFormatter.ofPattern("ddMM", Locale.ROOT)));
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() { return Set.of("object"); }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof Order submitted)) return false;
        var wanted = (Order) expected;
        return Objects.equals(submitted.getId(), wanted.getId())
                && Objects.equals(submitted.getCustomerCode(), wanted.getCustomerCode())
                && Objects.equals(submitted.getOrderDate(), wanted.getOrderDate())
                && Objects.equals(submitted.getShippingType(), wanted.getShippingType())
                && Objects.equals(submitted.getOrderCode(), wanted.getOrderCode());
    }
}
