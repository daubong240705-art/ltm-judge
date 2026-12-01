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
        var frequency = new LinkedHashMap<Integer, Integer>();
        input.chars().filter(Character::isLetterOrDigit).forEach(value -> frequency.merge(value, 1, Integer::sum));
        var result = new StringBuilder();
        frequency.forEach((value, count) -> {
            if (count >= 1) result.appendCodePoint(value).append(':').append(count).append(',');
        });
        return new Result(result.toString());
    }
}
