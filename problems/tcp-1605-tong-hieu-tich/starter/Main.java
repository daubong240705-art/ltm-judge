import java.io.*;
import java.net.Socket;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new Socket(host, 1605)) {
            var input = new DataInputStream(socket.getInputStream());
            var output = new DataOutputStream(socket.getOutputStream());
            output.writeUTF(identity);
            output.flush();
            var a = input.readInt();
            var b = input.readInt();
            var result = solve(a, b);
            output.writeInt(result.sum());
            output.writeInt(result.difference());
            output.writeInt(result.product());
            output.flush();
        }
    }
    record Result(int sum, int difference, int product) {}
    static Result solve(int a, int b) {
        throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
    }
}
