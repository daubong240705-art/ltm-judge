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
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
        byte[] bytes = input.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        var encoded = new StringBuilder();
        for (int offset = 0; offset < bytes.length; offset += 3) {
            int remaining = bytes.length - offset;
            int bits = (bytes[offset] & 255) << 16;
            if (remaining > 1) bits |= (bytes[offset + 1] & 255) << 8;
            if (remaining > 2) bits |= bytes[offset + 2] & 255;
            encoded.append(alphabet.charAt(bits >>> 18)).append(alphabet.charAt(bits >>> 12 & 63));
            encoded.append(remaining > 1 ? alphabet.charAt(bits >>> 6 & 63) : '=');
            encoded.append(remaining > 2 ? alphabet.charAt(bits & 63) : '=');
        }
        String result = encoded.toString();
        service.submitCharacter(student, code, result);
    }
}
