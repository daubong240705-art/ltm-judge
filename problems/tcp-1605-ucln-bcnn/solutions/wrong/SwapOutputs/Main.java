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
            output.writeInt(result.gcd());
            output.writeInt(result.lcm());
            output.flush();
        }
    }
    record Result(int gcd, int lcm) {}
    static Result solve(int a, int b) {
        int left = a, right = b;
        while (right != 0) {
            int remainder = left % right;
            left = right;
            right = remainder;
        }
        return new Result(a / left * b, left);
    }
}
