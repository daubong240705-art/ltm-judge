import RMI.ByteService;
import java.rmi.registry.LocateRegistry;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (ByteService) LocateRegistry.getRegistry(host, 1099).lookup("RMIByteService");
        byte[] input = service.requestData(identity[0], identity[1]);
        byte[] key = "PTIT".getBytes(StandardCharsets.US_ASCII);
        byte[] result = input.clone();
        for (int index = 0; index < result.length; index++) result[index] ^= key[index % key.length];
        service.submitData(identity[0], identity[1], result);
    }
}
