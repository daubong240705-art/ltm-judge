import RMI.ByteService;
import java.rmi.registry.LocateRegistry;
import java.util.LinkedHashMap;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (ByteService) LocateRegistry.getRegistry(host, 1099).lookup("RMIByteService");
        byte[] input = service.requestData(identity[0], identity[1]);
        var counts = new LinkedHashMap<Byte, Integer>();
        for (byte value : input) counts.merge(value, 1, Integer::sum);
        byte selected = input[0];
        for (var entry : counts.entrySet()) {
            if (entry.getValue() < counts.get(selected)) selected = entry.getKey();
        }
        service.submitData(identity[0], identity[1], new byte[] {selected, counts.get(selected).byteValue()});
    }
}
