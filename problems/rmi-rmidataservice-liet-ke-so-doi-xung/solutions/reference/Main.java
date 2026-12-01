import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (DataService) LocateRegistry.getRegistry(host, 1099).lookup("RMIDataService");
        String input = (String) service.requestData(identity[0], identity[1]);
        var result = new ArrayList<Integer>();
        String[] bounds = input.split(";");
        int start = Integer.parseInt(bounds[0].trim()), end = Integer.parseInt(bounds[1].trim());
        for (int number = start; number < end; number++) {
            long reverse = 0;
            for (int digit = number; digit > 0; digit /= 10) reverse = reverse * 10 + digit % 10;
            if (reverse == number) result.add(number);
        }
        service.submitData(identity[0], identity[1], result);
    }
}
