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
            String[] words = data.toLowerCase().replaceAll("[^a-z0-9 ]", "").trim().split("\\s+");
            Map<String, Integer> counts = new TreeMap<>();
            for (int i = 0; i + 1 < words.length; i++) counts.merge(words[i] + "_" + words[i + 1], 1, Integer::sum);
            List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
            entries.sort((a, b) -> b.getValue().equals(a.getValue()) ? a.getKey().compareTo(b.getKey()) : b.getValue() - a.getValue());
            List<String> parts = new ArrayList<>();
            for (int i = 0; i < Math.min(3, entries.size()); i++) parts.add(entries.get(i).getKey() + "=" + entries.get(i).getValue());
            String result = String.join("|", parts);
            output.write(result);
            output.newLine();
            output.flush();
        }
    }
}
