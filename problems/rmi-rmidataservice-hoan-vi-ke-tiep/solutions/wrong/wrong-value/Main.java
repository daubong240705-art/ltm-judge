import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (DataService) LocateRegistry.getRegistry(host, 1099).lookup("RMIDataService");
        String input = (String) service.requestData(identity[0], identity[1]);
        String result = Arrays.stream(input.split(",")).sorted().collect(java.util.stream.Collectors.joining(",", "", ","));
        service.submitData(identity[0], identity[1], result);
    }
}
