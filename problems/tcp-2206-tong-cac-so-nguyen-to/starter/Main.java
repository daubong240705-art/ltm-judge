import java.net.Socket;
import java.util.Arrays;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {
    public static void main(String[] args) throws Exception {
        try (var socket = new Socket(System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1"), 2206)) {
            var output = socket.getOutputStream();
            output.write(System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode").getBytes(UTF_8));
            String csv = new String(socket.getInputStream().readNBytes(23), UTF_8);
            throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
        }
    }
}
