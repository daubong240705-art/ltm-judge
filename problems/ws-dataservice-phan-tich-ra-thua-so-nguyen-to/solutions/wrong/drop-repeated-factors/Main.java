import java.util.*;
import vn.medianews.DataService_Service;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv("SELFTEST_HOST");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/DataService?wsdl").toURL();
        var service = new DataService_Service(wsdl).getDataServicePort();
        List<Integer> input = service.getData(student, code);
        var result = new ArrayList<String>();
        for (int number : input) {
            var factors = new ArrayList<String>();
            for (int factor = 2; number > 1; factor++) {
                while (number % factor == 0) {
                    factors.add(Integer.toString(factor));
                    number /= factor;
                }
            }
            result.add(String.join(", ", new LinkedHashSet<>(factors)));
        }
        service.submitDataStringArray(student, code, result);
    }
}
