import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (DataService) LocateRegistry.getRegistry(host, 1099).lookup("RMIDataService");
        int[] input = (int[]) service.requestData(identity[0], identity[1]);
        var result = new ArrayList<Integer>();
        if (input[0] > input[1]) result.add(1);
        for (int index = 1; index < input.length - 1; index++) {
            if (input[index - 1] < input[index] && input[index + 1] < input[index]) result.add(index + 1);
        }
        if (input[input.length - 1] > input[input.length - 2]) result.add(input.length);
        service.submitData(identity[0], identity[1], result);
    }
}
