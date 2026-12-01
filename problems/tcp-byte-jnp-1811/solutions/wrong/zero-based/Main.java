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
        String[] values = input.split(",");
        boolean[] composite = new boolean[values.length + 1];
        for (int factor = 2; factor * factor <= values.length; factor++) {
            if (composite[factor]) continue;
            for (int multiple = factor * factor; multiple <= values.length; multiple += factor) {
                composite[multiple] = true;
            }
        }
        int primeSum = 0;
        int xor = 0;
        for (int position = 1; position <= values.length; position++) {
            int value = Integer.parseInt(values[position - 1]);
            if (position > 2 && !composite[position - 1]) primeSum += value;
            xor ^= value;
        }
        return "primeSum=" + (primeSum % 65536) + ";xor=" + xor;
    }
}
