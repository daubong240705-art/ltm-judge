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
        long target = 2 * Arrays.stream(values).asLongStream().sum();
        long best = Long.MAX_VALUE;
        int first = 0, second = 1;
        for (int left = 0; left < values.length; left++) {
            for (int right = left + 1; right < values.length; right++) {
                long distance = Math.abs(((long) values[left] + values[right]) * values.length - target);
                if (best == Long.MAX_VALUE || distance > best) {
                    best = distance;
                    first = left;
                    second = right;
                }
            }
        }
        return values[first] + "," + values[second];
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
