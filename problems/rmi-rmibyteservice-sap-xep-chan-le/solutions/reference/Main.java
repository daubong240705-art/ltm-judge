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
        byte[] result = new byte[input.length];
        int index = 0;
        for (byte value : input) if (value % 2 == 0) result[index++] = value;
        for (byte value : input) if (value % 2 != 0) result[index++] = value;
        service.submitData(identity[0], identity[1], result);
    }
}
