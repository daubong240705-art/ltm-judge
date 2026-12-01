import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.*;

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
            String data = input.readLine();
            List<String> ids = new ArrayList<>();
            double total = 0;
            for (String line : data.split("\\|\\|")) {
                String[] fields = line.trim().split("\\s+");
                int risk = 0;
                double amount = 0;
                for (String field : fields) {
                    if (field.startsWith("risk=")) risk = Integer.parseInt(field.substring(5));
                    if (field.startsWith("amount=")) amount = Double.parseDouble(field.substring(7));
                }
                if (risk >= 70 || amount >= 5000) { ids.add(fields[0]); total += amount; }
            }
            String result = String.format(Locale.US, "count=%d;ids=%s;amount=%.2f", ids.size(), String.join(",", ids), total);
            output.write(result);
            output.newLine();
            output.flush();
        }
    }
}
