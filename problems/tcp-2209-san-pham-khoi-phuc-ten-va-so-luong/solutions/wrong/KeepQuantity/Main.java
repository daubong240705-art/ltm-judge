import TCP.Product917;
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
            var value = (Product917) input.readObject();
            output.writeObject(solve(value));
            output.flush();
        }
    }
    static Product917 solve(Product917 value) {
        String[] words = value.name.strip().split("\\s+");
        String first = words[0];
        words[0] = words[words.length - 1];
        words[words.length - 1] = first;
        int quantity = Integer.parseInt(new StringBuilder(Integer.toString(value.quantity)).reverse().toString());
        return new Product917(value.id, value.code, String.join(" ", words), value.quantity);
    }
}
