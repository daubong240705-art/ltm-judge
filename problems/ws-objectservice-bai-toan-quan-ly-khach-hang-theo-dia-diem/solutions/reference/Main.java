import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import javax.xml.datatype.XMLGregorianCalendar;
import vn.medianews.ObjectService_Service;
import vn.medianews.Customer;

public class Main {
    static LocalDate day(XMLGregorianCalendar c) { return LocalDate.of(c.getYear(), c.getMonth(), c.getDay()); }
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "203.162.10.109");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/ObjectService?wsdl").toURL();
        var service = new ObjectService_Service(wsdl).getObjectServicePort();
        List<Customer> list = service.requestListCustomer(student, code);
        List<Customer> result = new ArrayList<>();
        for (Customer c : list) if (c.getTotalSpent() > 5000 && c.getPurchaseCount() >= 5) result.add(c);
        service.submitListCustomer(student, code, result);
    }
}
