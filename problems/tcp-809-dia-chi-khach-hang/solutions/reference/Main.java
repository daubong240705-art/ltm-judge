import TCP.Address;
import java.io.*;
import java.net.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new Socket(host, 2209)) {
            var output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            var input = new ObjectInputStream(socket.getInputStream());
            output.writeObject(identity);
            output.flush();
            var value = (Address) input.readObject();
            output.writeObject(solve(value));
            output.flush();
        }
    }
    static Address solve(Address value) {
        String address = titles(value.addressLine.replaceAll("[^\\p{L}\\p{N}\\s]", ""));
        return new Address(value.id, value.code, address, value.city, value.postalCode.replaceAll("[^0-9-]", ""));
    }
    static String title(String word) {
        return word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT);
    }
    static String titles(String text) {
        return Arrays.stream(text.strip().split("\\s+")).map(Main::title).collect(java.util.stream.Collectors.joining(" "));
    }
}
