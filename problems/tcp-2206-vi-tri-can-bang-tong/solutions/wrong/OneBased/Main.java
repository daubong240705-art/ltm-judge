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
        int[] values = numbers(input);
        long left = 0, right = Arrays.stream(values).asLongStream().sum(), best = Long.MAX_VALUE;
        String result = "";
        for (int index = 0; index < values.length; index++) {
            right -= values[index];
            long difference = Math.abs(left - right);
            if (difference < best) {
                best = difference;
                result = (index + 1) + "," + left + "," + right + "," + best;
            }
            left += values[index];
        }
        return result;
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
