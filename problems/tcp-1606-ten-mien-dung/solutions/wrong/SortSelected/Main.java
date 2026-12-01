import java.io.*;
import java.net.Socket;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new Socket(host, 1606)) {
            var incoming = new BufferedReader(new InputStreamReader(socket.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
            var output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), java.nio.charset.StandardCharsets.UTF_8));
            output.write(identity);
            output.newLine();
            output.flush();
            var domains = incoming.readLine();
            var result = solve(domains);
            output.write(result.result());
            output.newLine();
            output.flush();
        }
    }
    record Result(String result) {}
    static Result solve(String domains) {
        var selected = Arrays.stream(domains.split(",")).map(String::trim).filter(domain -> domain.endsWith(".edu"));
        return new Result(selected.sorted().collect(java.util.stream.Collectors.joining(", ")));
    }
}
