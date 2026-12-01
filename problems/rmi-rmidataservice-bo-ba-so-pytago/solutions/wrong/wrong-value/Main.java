import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (DataService) LocateRegistry.getRegistry(host, 1099).lookup("RMIDataService");
        int input = (Integer) service.requestData(identity[0], identity[1]);
        var result = new ArrayList<>(List.of(new ArrayList<>(List.of(3, 4, 6))));
        service.submitData(identity[0], identity[1], result);
    }
}
