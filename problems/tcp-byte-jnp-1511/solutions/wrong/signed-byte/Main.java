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
        int sum = java.util.Arrays.stream(input.split(",")).mapToInt(Integer::parseInt).filter(value -> value < 128).sum();
        return Integer.toString(sum % 256);
    }
}
