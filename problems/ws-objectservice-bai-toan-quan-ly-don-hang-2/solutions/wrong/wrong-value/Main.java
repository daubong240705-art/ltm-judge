import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import javax.xml.datatype.XMLGregorianCalendar;
import vn.medianews.ObjectService_Service;
import vn.medianews.Order;

public class Main {
    static LocalDate day(XMLGregorianCalendar c) { return LocalDate.of(c.getYear(), c.getMonth(), c.getDay()); }
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "203.162.10.109");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/ObjectService?wsdl").toURL();
        var service = new ObjectService_Service(wsdl).getObjectServicePort();
        List<Order> list = service.requestListOrder(student, code);
        Order max = Collections.max(list, Comparator.comparing(Order::getAmount));
        List<Order> result = new ArrayList<>();
        result.add(max);
        service.submitListOrder(student, code, result);
    }
}
