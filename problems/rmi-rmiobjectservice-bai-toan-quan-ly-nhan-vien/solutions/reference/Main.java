import RMI.ObjectService;
import RMI.Employee;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "localhost");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        var input = (Employee) service.requestObject(student, code);
        int experience = input.getExperienceYears();
        int digits = 0;
        for (int remaining = experience; remaining > 0; remaining /= 10) digits += remaining % 10;
        int divisors = 0;
        for (int candidate = 1; candidate <= experience; candidate++) {
            if (experience % candidate == 0) divisors++;
        }
        double factor = (experience + digits + divisors) / 100.0;
        input.setFinalSalary(input.getBaseSalary() * (1 + factor));
        service.submitObject(student, code, input);
    }
}
