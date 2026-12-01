import java.util.*;
import vn.medianews.ObjectService_Service;
import vn.medianews.ProductY;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "203.162.10.109");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/ObjectService?wsdl").toURL();
        var service = new ObjectService_Service(wsdl).getObjectServicePort();
        ProductY input = service.requestProductY(student, code);
        input.setFinalPrice(input.getPrice() * (1 + input.getTaxRate() / 100f) * (1 - input.getDiscount() / 100f));
        service.submitProductY(student, code, input);
    }
}
