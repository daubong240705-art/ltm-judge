import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (DataService) LocateRegistry.getRegistry(host, 1099).lookup("RMIDataService");
        String input = (String) service.requestData(identity[0], identity[1]);
        var result = new ArrayList<ArrayList<Integer>>();
        String[] parts = input.split(";");
        int[] values = Arrays.stream(parts[0].split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
        int size = Integer.parseInt(parts[1].trim());
        int[] positions = new int[size];
        for (int index = 0; index < size; index++) positions[index] = index;
        while (true) {
            var combination = new ArrayList<Integer>();
            for (int position : positions) combination.add(values[position]);
            result.add(combination);
            int index = size - 1;
            while (index >= 0 && positions[index] == values.length - size + index) index--;
            if (index < 0) break;
            positions[index]++;
            for (int next = index + 1; next < size; next++) positions[next] = positions[next - 1] + 1;
        }
        service.submitData(identity[0], identity[1], result);
    }
}
