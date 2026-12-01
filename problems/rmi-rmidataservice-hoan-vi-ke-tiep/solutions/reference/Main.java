import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (DataService) LocateRegistry.getRegistry(host, 1099).lookup("RMIDataService");
        String input = (String) service.requestData(identity[0], identity[1]);
        int[] values = Arrays.stream(input.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
        int suffix = values.length - 1;
        while (suffix > 0 && values[suffix - 1] >= values[suffix]) suffix--;
        if (suffix > 0) {
            int swap = values.length - 1;
            while (values[swap] <= values[suffix - 1]) swap--;
            int value = values[swap];
            values[swap] = values[suffix - 1];
            values[suffix - 1] = value;
        }
        for (int left = suffix, right = values.length - 1; left < right; left++, right--) {
            int value = values[left];
            values[left] = values[right];
            values[right] = value;
        }
        String result = Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
        service.submitData(identity[0], identity[1], result);
    }
}
