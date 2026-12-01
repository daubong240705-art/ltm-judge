import RMI.ObjectService;
import RMI.ProductX;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "localhost");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        var input = (ProductX) service.requestObject(student, code);
        int discount = 0;
        for (char character : input.getDiscountCode().toCharArray()) {
            if (Character.isDigit(character)) discount += Character.digit(character, 10);
        }
        input.setDiscount(discount);
        service.submitObject(student, code, input);
    }
}
