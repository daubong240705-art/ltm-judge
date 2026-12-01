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
        var fields = java.util.regex.Pattern.compile("[\"'](\\w+)[\"']\\s*:\\s*(?:\"([^\"]*)\"|(-?\\d+))").matcher(input);
        var even = new StringJoiner(", ");
        var odd = new StringJoiner(", ");
        boolean firstGroup = true;
        while (fields.find()) {
            String value = fields.group(2) == null ? fields.group(3) : fields.group(2);
            (firstGroup ? even : odd).add(fields.group(1) + ": " + value);
            firstGroup = !firstGroup;
        }
        String result = even + "; " + odd;
        service.submitCharacter(student, code, result);
    }
}
