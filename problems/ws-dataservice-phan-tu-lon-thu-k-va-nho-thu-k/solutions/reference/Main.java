import java.util.*;
import vn.medianews.DataService_Service;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "203.162.10.109");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/DataService?wsdl").toURL();
        var service = new DataService_Service(wsdl).getDataServicePort();
        List<Integer> input = service.getData(student, code);
        int rank = input.getFirst();
        var numbers = new ArrayList<>(input.subList(1, input.size()));
        Collections.sort(numbers);
        service.submitDataIntArray(student, code, List.of(numbers.get(numbers.size() - rank), numbers.get(rank - 1)));
    }
}
