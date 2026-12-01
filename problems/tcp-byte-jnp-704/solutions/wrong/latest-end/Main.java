import java.io.InputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (Socket socket = new Socket(host, 2206)) {
            socket.setSoTimeout(5000);
            var output = socket.getOutputStream();
            output.write(identity.getBytes(StandardCharsets.UTF_8));
            output.flush();
            String input = receive(socket.getInputStream());
            output.write(solve(input).getBytes(StandardCharsets.UTF_8));
        }
    }

    static String receive(InputStream input) throws Exception {
        return new String(input.readAllBytes(), StandardCharsets.UTF_8);
    }

    static String solve(String input) {
        int[] values = java.util.Arrays.stream(input.split(",")).mapToInt(Integer::parseInt).toArray();
        int[] lengths = new int[values.length];
        int[] previous = new int[values.length];
        int best = 0;
        for (int end = 0; end < values.length; end++) {
            lengths[end] = 1;
            previous[end] = -1;
            for (int prior = 0; prior < end; prior++) {
                if (values[prior] < values[end] && lengths[prior] + 1 > lengths[end]) {
                    lengths[end] = lengths[prior] + 1;
                    previous[end] = prior;
                }
            }
            if (lengths[end] >= lengths[best]) best = end;
        }
        var result = new java.util.ArrayDeque<String>();
        for (int end = best; end >= 0; end = previous[end]) result.addFirst(Integer.toString(values[end]));
        return String.join(",", result) + ";" + lengths[best];
    }
}
