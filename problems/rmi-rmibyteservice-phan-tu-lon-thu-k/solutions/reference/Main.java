import RMI.ByteService;
import java.rmi.registry.LocateRegistry;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (ByteService) LocateRegistry.getRegistry(host, 1099).lookup("RMIByteService");
        byte[] input = service.requestData(identity[0], identity[1]);
        int count = input.length - 1;
        int rank = input[count];
        byte[] sorted = Arrays.copyOf(input, count);
        Arrays.sort(sorted);
        byte selected = sorted[count - rank];
        int position = 0;
        while (input[position] != selected) position++;
        byte[] result = {selected, (byte) (position + 1)};
        service.submitData(identity[0], identity[1], result);
    }
}
