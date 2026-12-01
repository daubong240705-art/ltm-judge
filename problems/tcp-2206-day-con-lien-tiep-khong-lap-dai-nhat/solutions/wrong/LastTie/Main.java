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
        int left = 0, start = 0, length = 0;
        Map<Character,Integer> previous = new HashMap<>();
        for (int right = 0; right < input.length(); right++) {
            Integer index = previous.put(input.charAt(right), right);
            if (index != null) left = Math.max(left, index + 1);
            if (right - left + 1 >= length) {
                length = right - left + 1;
                start = left;
            }
        }
        return input.substring(start, start + length) + ";" + length;
    }
    static int[] numbers(String input) {
        return Arrays.stream(input.split("[,|]")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
