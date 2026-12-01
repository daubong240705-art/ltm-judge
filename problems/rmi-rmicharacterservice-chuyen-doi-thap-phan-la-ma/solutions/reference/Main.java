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
        int number = Integer.parseInt(input);
        String[] hundreds = {"", "C", "CC", "CCC", "CD", "D", "DC", "DCC", "DCCC", "CM"};
        String[] tens = {"", "X", "XX", "XXX", "XL", "L", "LX", "LXX", "LXXX", "XC"};
        String[] ones = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};
        String result = "M".repeat(number / 1000) + hundreds[number / 100 % 10] + tens[number / 10 % 10] + ones[number % 10];
        service.submitCharacter(student, code, result);
    }
}
