import RMI.ObjectService;
import RMI.Order;
import java.util.Locale;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "localhost");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        var input = (Order) service.requestObject(student, code);
        String shippingPrefix = input.getShippingType().substring(0, 2).toUpperCase(Locale.ROOT);
        String customer = input.getCustomerCode();
        String[] date = input.getOrderDate().split("-");
        input.setOrderCode(shippingPrefix + customer.substring(customer.length() - 3) + date[2] + date[1]);
        service.submitObject(student, code, input);
    }
}
