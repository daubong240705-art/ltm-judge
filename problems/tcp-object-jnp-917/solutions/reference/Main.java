import TCP.Laptop;
import java.io.*;
import java.net.Socket;
import java.util.*;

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
            var value = (Laptop) input.readObject();
            String[] w = value.name.trim().split("\\s+");
            String t = w[0]; w[0] = w[w.length - 1]; w[w.length - 1] = t;
            int quantity = Integer.parseInt(new StringBuilder(Integer.toString(value.quantity)).reverse().toString());
            var result = new Laptop(value.id, value.code, String.join(" ", w), quantity);
            output.writeObject(result);
            output.flush();
        }
    }
}
