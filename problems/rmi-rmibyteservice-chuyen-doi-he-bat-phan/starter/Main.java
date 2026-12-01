import java.util.*;
import RMI.ByteService;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = "203.162.10.109";
        String student = "MA_SINH_VIEN", code = "MA_CAU_HOI";
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ByteService) registry.lookup("RMIByteService");
        byte[] input = service.requestData(student, code);
    }
}
