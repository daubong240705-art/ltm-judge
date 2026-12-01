import TCP.Product;
import java.io.*;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws Exception {
        try (var socket = new Socket(System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1"), 2209)) {
            var output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            var input = new ObjectInputStream(socket.getInputStream());
            output.writeObject(System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode"));
            output.flush();
            var product = (Product) input.readObject();
            throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
        }
    }
}
