import RMI.ObjectService;
import RMI.ProductX;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = "localhost";
        String student = "MA_SINH_VIEN", code = "MA_CAU_HOI";
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        var input = (ProductX) service.requestObject(student, code);
    }
}
