import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import javax.xml.datatype.XMLGregorianCalendar;
import vn.medianews.ObjectService_Service;
import vn.medianews.StudentY;

public class Main {
    static LocalDate day(XMLGregorianCalendar c) { return LocalDate.of(c.getYear(), c.getMonth(), c.getDay()); }
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "203.162.10.109");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/ObjectService?wsdl").toURL();
        var service = new ObjectService_Service(wsdl).getObjectServicePort();
        List<StudentY> list = service.requestListStudentY(student, code);
        Map<String, Float> min = new HashMap<>();
        for (StudentY s : list) min.merge(s.getSubject(), s.getScore(), Math::min);
        List<StudentY> result = new ArrayList<>();
        for (StudentY s : list) if (s.getScore() == min.get(s.getSubject())) result.add(s);
        service.submitListStudentY(student, code, result);
    }
}
