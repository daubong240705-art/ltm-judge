import RMI.*;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (ObjectService) LocateRegistry.getRegistry(host, 1099).lookup("RMIObjectService");
        var ticket = (TicketSla) service.requestObject(identity[0], identity[1]);
        ticket.setAction("ESCALATE_L3");
        service.submitObject(identity[0], identity[1], ticket);
    }
}
