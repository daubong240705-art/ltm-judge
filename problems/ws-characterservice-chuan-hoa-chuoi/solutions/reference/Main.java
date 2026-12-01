import java.util.*;
import vn.medianews.CharacterService_Service;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "203.162.10.109");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var wsdl = java.net.URI.create("http://" + host + ":8080/JNPWS/CharacterService?wsdl").toURL();
        var service = new CharacterService_Service(wsdl).getCharacterServicePort();
        String input = service.requestString(student, code);
        var words = input.replace('_', ' ').trim().toLowerCase(Locale.ROOT).split("\s+");
        var pascal = new StringBuilder();
        var camel = new StringBuilder(words[0]);
        for (int index = 0; index < words.length; index++) {
            String word = words[index];
            String title = Character.toUpperCase(word.charAt(0)) + word.substring(1);
            pascal.append(title);
            if (index > 0) camel.append(title);
        }
        String snake = String.join("_", words);
        service.submitCharacterStringArray(student, code, List.of(pascal.toString(), camel.toString(), snake));
    }
}
