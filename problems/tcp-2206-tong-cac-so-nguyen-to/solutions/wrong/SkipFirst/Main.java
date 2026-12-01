import java.net.Socket;
import java.util.Arrays;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {
    public static void main(String[] args) throws Exception {
        try (var socket = new Socket(System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1"), 2206)) {
            var output = socket.getOutputStream();
            output.write(System.getenv("SELFTEST_ID").getBytes(UTF_8));
            String csv = new String(socket.getInputStream().readNBytes(23), UTF_8);
            int sum = Arrays.stream(csv.split(",")).skip(1).mapToInt(Integer::parseInt).filter(Main::prime).sum();
            output.write(Integer.toString(sum).getBytes(UTF_8));
        }
    }
    private static boolean prime(int number) {
        if (number < 2) return false;
        for (int divisor = 2; divisor <= number / divisor; divisor++) if (number % divisor == 0) return false;
        return true;
    }
}
