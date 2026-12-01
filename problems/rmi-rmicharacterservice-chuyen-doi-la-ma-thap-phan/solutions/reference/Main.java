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
        var values = Map.of('I', 1, 'V', 5, 'X', 10, 'L', 50, 'C', 100, 'D', 500, 'M', 1000);
        int total = 0;
        for (int index = 0; index < input.length(); index++) {
            int value = values.get(input.charAt(index));
            boolean subtract = index + 1 < input.length() && value < values.get(input.charAt(index + 1));
            total += subtract ? -value : value;
        }
        String result = Integer.toString(total);
        service.submitCharacter(student, code, result);
    }
}
