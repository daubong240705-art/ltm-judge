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
            var number = input.readInt();
            var result = solve(number);
            output.writeUTF(result.result());
            output.flush();
        }
    }
    record Result(String result) {}
    static Result solve(int number) {
        return new Result(Integer.toString(number + 1, 2) + ";" + Integer.toString(number, 16).toUpperCase(Locale.ROOT));
    }
}
