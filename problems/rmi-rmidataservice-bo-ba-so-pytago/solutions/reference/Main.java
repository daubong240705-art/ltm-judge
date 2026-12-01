import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (DataService) LocateRegistry.getRegistry(host, 1099).lookup("RMIDataService");
        int input = (Integer) service.requestData(identity[0], identity[1]);
        var result = new ArrayList<ArrayList<Integer>>();
        for (int third = 5; third <= input; third++) {
            for (int first = 1, second = third - 1; first < second;) {
                long square = (long) first * first + (long) second * second;
                long target = (long) third * third;
                if (square == target) result.add(new ArrayList<>(List.of(first, second, third)));
                if (square < target) first++;
                else second--;
            }
        }
        service.submitData(identity[0], identity[1], result);
    }
}
