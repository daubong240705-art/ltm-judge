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
        var grouped = new TreeMap<Long, StringJoiner>();
        for (String word : input.stream().sorted().toList()) {
            long vowels = word.toLowerCase(Locale.ROOT).chars().filter(letter -> "aeiou".indexOf(letter) >= 0).count();
            grouped.computeIfAbsent(vowels, ignored -> new StringJoiner(", ")).add(word);
        }
        var result = grouped.values().stream().map(StringJoiner::toString).toList();
        service.submitCharacterStringArray(student, code, result.reversed());
    }
}
