import RMI.*;
import java.rmi.registry.LocateRegistry;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").split(";", 2);
        var service = (ObjectService) LocateRegistry.getRegistry(host, 1099).lookup("RMIObjectService");
        var ticket = (TicketSla) service.requestObject(identity[0], identity[1]);
        int age = ticket.getOpenedHoursAgo();
        String priority = ticket.getPriority();
        boolean breached = switch (priority) {
            case "CRITICAL" -> age > 2;
            case "HIGH" -> age > 8;
            case "MEDIUM" -> age > 24;
            case "LOW" -> age > 72;
            default -> throw new IllegalArgumentException(priority);
        };
        ticket.setBreached(breached);
        if (!breached) ticket.setAction("MONITOR");
        else if (priority.equals("CRITICAL") || age > 96) ticket.setAction("ESCALATE_L2");
        else ticket.setAction("ESCALATE_L1");
        service.submitObject(identity[0], identity[1], ticket);
    }
}
