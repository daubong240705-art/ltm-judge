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
        String[] parts = input.split(";", 2);
        var encoded = new StringBuilder();
        int keyIndex = 0;
        for (char letter : parts[1].toCharArray()) {
            int shift = parts[0].charAt(keyIndex) - 'A';
            char end = letter <= 'Z' ? 'Z' : 'z';
            int shifted = letter + shift;
            encoded.append((char) (shifted > end ? shifted - 26 : shifted));
            keyIndex = (keyIndex + 1) % parts[0].length();
        }
        String result = encoded.toString();
        service.submitCharacter(student, code, result);
    }
}
