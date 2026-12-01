import java.util.*;
import RMI.ObjectService;
import RMI.Product;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "203.162.10.109");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        Product input = (Product) service.requestObject(student, code);
        input.setCode(input.getCode().toUpperCase(Locale.ROOT));
        input.setExportPrice(input.getImportPrice() * 1.2);
        service.submitObject(student, code, input);
    }
}
