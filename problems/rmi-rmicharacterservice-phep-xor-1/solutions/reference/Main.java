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
        char[] letters = parts[1].toCharArray();
        for (int index = 0; index < letters.length; index++) letters[index] ^= parts[0].charAt(index % parts[0].length());
        String result = new String(letters);
        service.submitCharacter(student, code, result);
    }
}
