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
        var decoded = new StringBuilder();
        for (char letter : input.toCharArray()) {
            char base = letter <= 'Z' ? 'A' : 'a';
            decoded.append((char) (base + (letter - base + 19) % 26));
        }
        service.submitCharacter(student, code, decoded.toString());
    }
}
