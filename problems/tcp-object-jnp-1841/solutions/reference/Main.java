import TCP.Product;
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
            var value = (Product) input.readObject();
            double fee = value.price >= 800 ? 15 : 0;
            double price = Math.round((value.price * (100 - value.discount) / 100.0 * 1.08 + fee) * 100) / 100.0;
            var result = new Product(value.id, value.discount, price, value.name);
            output.writeObject(result);
            output.flush();
        }
    }
}
