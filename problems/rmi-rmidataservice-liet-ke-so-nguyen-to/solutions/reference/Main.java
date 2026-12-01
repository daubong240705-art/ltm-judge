import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (DataService) LocateRegistry.getRegistry(host, 1099).lookup("RMIDataService");
        int input = (Integer) service.requestData(identity[0], identity[1]);
        var result = new ArrayList<Integer>();
        for (int number = 2; number <= input; number++) {
            boolean prime = true;
            for (int divisor = 2; divisor <= number / divisor; divisor++) {
                if (number % divisor == 0) { prime = false; break; }
            }
            if (prime) result.add(number);
        }
        service.submitData(identity[0], identity[1], result);
    }
}
