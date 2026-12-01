import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import javax.xml.datatype.XMLGregorianCalendar;
import vn.medianews.ObjectService_Service;
import vn.medianews.Project;

public class Main {
    static LocalDate day(XMLGregorianCalendar c) { return LocalDate.of(c.getYear(), c.getMonth(), c.getDay()); }
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "203.162.10.109");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/ObjectService?wsdl").toURL();
        var service = new ObjectService_Service(wsdl).getObjectServicePort();
        List<Project> list = service.requestListProject(student, code);
        LocalDate limit = LocalDate.now().plusDays(15);
        List<Project> result = new ArrayList<>();
        for (Project p : list) if (p.getCompletionPercentage() >= 80 && !day(p.getDueDate()).isAfter(limit)) result.add(p);
        service.submitListProject(student, code, result);
    }
}
