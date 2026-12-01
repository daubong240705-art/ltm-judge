import java.util.*;
import vn.medianews.CharacterService_Service;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "36.50.135.242");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":2221/CharacterService?wsdl").toURL();
        var service = new CharacterService_Service(wsdl).getCharacterServicePort();
        List<Integer> input = service.requestCharacter(student, code);
        var result = new ArrayList<>(input);
        Collections.rotate(result, input.getFirst());
        service.submitCharacterCharArray(student, code, result);
    }
}
