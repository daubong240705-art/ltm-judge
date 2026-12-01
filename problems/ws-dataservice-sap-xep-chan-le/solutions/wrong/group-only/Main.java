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
        var even = input.stream().filter(number -> number % 2 == 0).toList();
        var odd = input.stream().filter(number -> number % 2 != 0).toList();
        var result = new ArrayList<Integer>();
        for (int index = 0; index < Math.max(even.size(), odd.size()); index++) {
            if (index < even.size()) result.add(even.get(index));
            if (index < odd.size()) result.add(odd.get(index));
        }
        result.clear();
        result.addAll(even);
        result.addAll(odd);
        service.submitDataIntArray(student, code, result);
    }
}
