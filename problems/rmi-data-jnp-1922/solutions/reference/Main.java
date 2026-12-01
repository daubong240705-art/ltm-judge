import RMI.*;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (DataService) LocateRegistry.getRegistry(host, 1099).lookup("RMIDataService");
        String csv = (String) service.requestData(identity[0], identity[1]);
        double[] values = Arrays.stream(csv.split(",")).mapToDouble(Double::parseDouble).toArray();
        double sum = 0;
        for (double value : values) sum += value;
        double mean = sum / values.length;
        double squares = 0;
        for (double value : values) squares += (value - mean) * (value - mean);
        Arrays.sort(values);
        double percentile = values[(int) Math.ceil(values.length * 0.95) - 1];
        service.submitData(identity[0], identity[1], String.format(Locale.ROOT,
                "average=%.2f;stddev=%.2f;p95=%.2f", mean, Math.sqrt(squares / values.length), percentile));
    }
}
