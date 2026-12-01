import RMI.ObjectService;
import RMI.Ticket;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "localhost");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        var input = (Ticket) service.requestObject(student, code);
        String name = input.getEventName();
        String date = input.getSaleDate();
        String[] parts = date.split("/");
        char largest = '9', smallest = '0';
        while (date.indexOf(largest) >= 0) largest--;
        while (date.indexOf(smallest) >= 0) smallest++;
        input.setTicketCode("" + Character.toUpperCase(name.charAt(0))
                + Character.toUpperCase(name.charAt(name.length() - 1)) + parts[1] + parts[0] + largest + smallest);
        service.submitObject(student, code, input);
    }
}
