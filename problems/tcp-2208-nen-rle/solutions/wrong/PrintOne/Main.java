import java.io.*;
import java.net.Socket;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new Socket(host, 2208)) {
            var incoming = new BufferedReader(new InputStreamReader(socket.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
            var output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), java.nio.charset.StandardCharsets.UTF_8));
            output.write(identity);
            output.newLine();
            output.flush();
            var input = incoming.readLine();
            var result = solve(input);
            output.write(result.result());
            output.newLine();
            output.flush();
        }
    }
    record Result(String result) {}
    static Result solve(String input) {
        var result = new StringJoiner(" ");
        for (String word : input.strip().split("\\s+")) {
            String reversed = new StringBuilder(word).reverse().toString();
            var encoded = new StringBuilder();
            int start = 0;
            while (start < reversed.length()) {
                int end = start + 1;
                while (end < reversed.length() && reversed.charAt(end) == reversed.charAt(start)) end++;
                encoded.append(reversed.charAt(start));
                if (end - start >= 1) encoded.append(end - start);
                start = end;
            }
            result.add(encoded.toString());
        }
        return new Result(result.toString());
    }
}
