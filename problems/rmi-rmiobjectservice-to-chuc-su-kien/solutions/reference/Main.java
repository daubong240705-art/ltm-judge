import RMI.ObjectService;
import RMI.Event;
import java.util.Locale;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "localhost");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        var input = (Event) service.requestObject(student, code);
        int attendance = input.getExpectedAttendance();
        String prefix = attendance >= 1000 ? "L" : attendance >= 500 ? "M" : "S";
        String name = input.getEventName().trim();
        String[] date = input.getEventDate().split("-");
        input.setEventCode(prefix + Character.toUpperCase(name.charAt(0))
                + Character.toUpperCase(name.charAt(name.length() - 1)) + date[2] + date[1]);
        service.submitObject(student, code, input);
    }
}
