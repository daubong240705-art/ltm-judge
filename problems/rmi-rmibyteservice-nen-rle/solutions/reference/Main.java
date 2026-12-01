import RMI.ByteService;
import java.nio.charset.StandardCharsets;
import java.rmi.registry.LocateRegistry;
import java.util.*;
import java.io.ByteArrayOutputStream;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (ByteService) LocateRegistry.getRegistry(host, 1099).lookup("RMIByteService");
        byte[] input = service.requestData(identity[0], identity[1]);
        var result = new ByteArrayOutputStream();
        byte previous = input[0];
        int count = 0;
        for (byte value : input) {
            if (value != previous) {
                result.write(previous);
                result.write(count);
                previous = value;
                count = 0;
            }
            count++;
        }
        result.write(previous);
        result.write(count);
        service.submitData(identity[0], identity[1], result.toByteArray());
    }
}
