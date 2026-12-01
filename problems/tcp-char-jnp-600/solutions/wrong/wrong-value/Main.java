import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new Socket(host, 2208)) {
            var input = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            var output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            output.write(identity);
            output.newLine();
            output.flush();
            String domains = input.readLine();
            var matches = new java.util.StringJoiner(", ");
            for (String domain : domains.split(", ")) if (domain.endsWith(".com")) matches.add(domain);
            output.write(matches.toString());
            output.newLine();
            output.flush();
        }
    }
}
