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
            String octal = Integer.toString(number, 8);
            String hex = Integer.toString(number, 16).toUpperCase(Locale.ROOT);
            result.add(hex + "|" + octal);
        }
        service.submitDataStringArray(student, code, result);
    }
}
