import java.util.*;
import RMI.CharacterService;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (CharacterService) registry.lookup("RMICharacterService");
        String input = service.requestCharacter(student, code);
        var counts = new LinkedHashMap<Character, Integer>();
        for (char letter : input.toCharArray()) counts.merge(letter, 1, Integer::sum);
        var output = new StringJoiner(", ", "{", "}");
        counts.forEach((letter, count) -> output.add("\"" + letter + "\": " + count));
        String result = output.toString();
        service.submitCharacter(student, code, result);
    }
}
