import RMI.ObjectService;
import RMI.Student;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "localhost");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        var input = (Student) service.requestObject(student, code);
        var names = new ArrayList<>(List.of(input.getName().trim().split("\\s+")));
        String givenName = names.removeLast().toUpperCase(Locale.ROOT);
        var normalized = new StringJoiner(" ");
        String studentId = String.format(Locale.ROOT, "B%02d%s_", input.getEnrollmentYear() % 100, givenName);
        for (String name : names) {
            char initial = Character.toUpperCase(name.charAt(0));
            normalized.add(initial + name.substring(1).toLowerCase(Locale.ROOT));
            studentId += initial;
        }
        input.setName(normalized.add(givenName).toString());
        input.setCode(studentId);
        service.submitObject(student, code, input);
    }
}
