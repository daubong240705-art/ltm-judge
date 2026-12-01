import RMI.ObjectService;
import RMI.Employee;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "localhost");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        var input = (Employee) service.requestObject(student, code);
        service.submitObject(student, code, input);
    }
}
