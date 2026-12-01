import TCP.Product;
import java.io.*;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws Exception {
        try (var socket = new Socket(System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1"), 2209)) {
            var output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            var input = new ObjectInputStream(socket.getInputStream());
            output.writeObject(System.getenv("SELFTEST_ID"));
            output.flush();
            var product = (Product) input.readObject();
            long integer = (long) product.price;
            int sum = 0;
            while (integer > 0) { sum += integer % 10; integer /= 10; }
            output.writeObject(new Product(product.id, sum + 1, product.price, product.name));
            output.flush();
        }
    }
}
