import java.util.*;
import vn.medianews.ObjectService_Service;
import vn.medianews.ProductY;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = "203.162.10.109";
        String student = "MA_SINH_VIEN", code = "MA_CAU_HOI";
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/ObjectService?wsdl").toURL();
        var service = new ObjectService_Service(wsdl).getObjectServicePort();
        ProductY input = service.requestProductY(student, code);
    }
}
