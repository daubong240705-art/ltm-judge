import java.io.*;
import java.net.Socket;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {
    private static void fail() { throw new IllegalStateException(); }
    public static void main(String[] args) throws Exception {
        try (var socket = new Socket(System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1"), 2208)) {
            var input = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF_8));
            var output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), UTF_8));
            output.write(System.getenv("SELFTEST_ID"));
            output.newLine();
            output.flush();
            String first = input.readLine(), second = input.readLine();
            fail();
            for (int index = 0; index < first.length(); index++) {
                char letter = first.charAt(index);
                if (second.indexOf(letter) < 0) output.write(letter);
            }
            output.newLine();
            output.flush();
        }
    }
}
