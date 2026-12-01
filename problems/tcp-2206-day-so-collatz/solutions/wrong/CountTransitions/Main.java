import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (Socket socket = new Socket(host, 2206)) {
            var output = socket.getOutputStream();
            output.write(identity.getBytes(StandardCharsets.UTF_8));
            output.flush();
            String input = new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            output.write(solve(input).getBytes(StandardCharsets.UTF_8));
        }
    }
    static String solve(String input) {
        long value = Long.parseLong(input);
        var output = new StringJoiner(" ");
        int count = 1;
        while (value != 1) {
            output.add(Long.toString(value));
            value = value % 2 == 0 ? value / 2 : 3 * value + 1;
            count++;
        }
        output.add("1");
        return output + "; " + (count - 1);
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
