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
            var ciphertext = input.readUTF();
            var shift = input.readInt();
            var result = solve(ciphertext, shift);
            output.writeUTF(result.plaintext());
            output.flush();
        }
    }
    record Result(String plaintext) {}
    static Result solve(String ciphertext, int shift) {
        throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
    }
}
