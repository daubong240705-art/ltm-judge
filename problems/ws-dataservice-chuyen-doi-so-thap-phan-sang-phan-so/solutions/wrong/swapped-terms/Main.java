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
        int numerator = (int) Math.round(input * 100);
        int denominator = 100;
        int first = Math.abs(numerator), second = denominator;
        while (second != 0) {
            int remainder = first % second;
            first = second;
            second = remainder;
        }
        var result = List.of(denominator / first, numerator / first);
        service.submitDataIntArray(student, code, result);
    }
}
