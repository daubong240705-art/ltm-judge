import java.util.*;
import vn.medianews.DataService_Service;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = "203.162.10.109";
        String student = "MA_SINH_VIEN", code = "MA_CAU_HOI";
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/DataService?wsdl").toURL();
        var service = new DataService_Service(wsdl).getDataServicePort();
        List<Integer> input = service.getData(student, code);
    }
}
