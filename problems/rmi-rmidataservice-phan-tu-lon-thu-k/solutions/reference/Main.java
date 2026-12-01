import java.util.*;
import RMI.DataService;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "203.162.10.109");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (DataService) registry.lookup("RMIDataService");
        String input = (String) service.requestData(student, code);
        var parts = input.split(";");
        int rank = Integer.parseInt(parts[1].trim());
        var values = new ArrayList<Integer>();
        for (String token : parts[0].split(",")) values.add(Integer.valueOf(token.trim()));
        values.sort(Comparator.reverseOrder());
        service.submitData(student, code, values.get(rank - 1));
    }
}
