import java.util.*;
import vn.medianews.DataService_Service;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv("SELFTEST_HOST");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/DataService?wsdl").toURL();
        var service = new DataService_Service(wsdl).getDataServicePort();
        double input = service.getDataDouble(student, code);
        int number = (int) input;
        var result = new ArrayList<Integer>();
        for (int divisor = 1; divisor <= number / divisor; divisor++) {
            if (number % divisor != 0) continue;
            result.add(divisor);
            if (divisor != number / divisor) result.add(number / divisor);
        }
        Collections.sort(result);
        result.addFirst(result.size());
        result.addLast(result.removeFirst());
        service.submitDataIntArray(student, code, result);
    }
}
