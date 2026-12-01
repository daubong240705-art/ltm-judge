import java.io.*;
import java.net.Socket;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new Socket(host, 2206)) {
            var input = new DataInputStream(socket.getInputStream());
            var output = new DataOutputStream(socket.getOutputStream());
            output.writeUTF(identity);
            output.flush();
            var n = input.readInt();
            List<Integer> numbers = new ArrayList<>();
            for (int index = 0; index < n; index++) numbers.add(input.readInt());
            var result = solve(n, numbers);
            output.writeInt(result.sum());
            output.writeFloat(result.mean());
            output.writeFloat(result.variance());
            output.flush();
        }
    }
    record Result(int sum, float mean, float variance) {}
    static Result solve(int n, List<Integer> numbers) {
        throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
    }
}
