import RMI.DataService;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (DataService) LocateRegistry.getRegistry(host, 1099).lookup("RMIDataService");
        String input = (String) service.requestData(identity[0], identity[1]);
        double sum = 0;
        var values = new ArrayList<Double>();
        for (String token : input.split(",")) {
            double value = Double.parseDouble(token);
            values.add(value);
            sum += value;
        }
        double mean = sum / values.size(), total = 0;
        for (double value : values) total += Math.pow(value - mean, 2);
        double variance = total / values.size();
        String result = String.format(Locale.ROOT, "%.2f : %.2f", variance, Math.sqrt(variance));
        service.submitData(identity[0], identity[1], result);
    }
}
