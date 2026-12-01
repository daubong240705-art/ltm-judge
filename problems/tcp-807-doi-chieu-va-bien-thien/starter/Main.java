import java.io.*;
import java.net.Socket;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new Socket(host, 2207)) {
            var input = new DataInputStream(socket.getInputStream());
            var output = new DataOutputStream(socket.getOutputStream());
            output.writeUTF(identity);
            output.flush();
            var numbers = input.readUTF();
            var result = solve(numbers);
            output.writeInt(result.turns());
            output.writeInt(result.variation());
            output.flush();
        }
    }
    record Result(int turns, int variation) {}
    static Result solve(String numbers) {
        throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
    }
}
