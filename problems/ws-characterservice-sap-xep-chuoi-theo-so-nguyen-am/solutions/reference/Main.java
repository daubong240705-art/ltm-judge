import java.util.*;
import vn.medianews.CharacterService_Service;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "203.162.10.109");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/CharacterService?wsdl").toURL();
        var service = new CharacterService_Service(wsdl).getCharacterServicePort();
        List<String> input = service.requestStringArray(student, code);
        var words = new ArrayList<>(input);
        words.sort(Comparator.comparingLong(word -> word.toLowerCase(Locale.ROOT).chars().filter(letter -> "aeiou".indexOf(letter) >= 0).count()));
        service.submitCharacterStringArray(student, code, words);
    }
}
