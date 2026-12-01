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
        var parts = new ArrayList<String>();
        for (int value : input) parts.add(Integer.toString(value));
        parts.sort(Comparator.<String>comparingInt(Integer::parseInt).reversed());
        String result = String.join("", parts);
        service.submitDataString(student, code, result);
    }
}
