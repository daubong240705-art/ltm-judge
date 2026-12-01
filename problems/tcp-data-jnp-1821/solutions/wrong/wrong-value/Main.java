import java.io.*;
import java.net.Socket;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new Socket(host, 2207)) {
            var input = new DataInputStream(socket.getInputStream());
            var output = new DataOutputStream(socket.getOutputStream());
            output.writeUTF(identity);
            output.flush();
            int n = input.readInt();
            String[] category = new String[n];
            double[] amount = new double[n];
            int[] quantity = new int[n];
            for (int i = 0; i < n; i++) {
                category[i] = input.readUTF();
                amount[i] = input.readDouble();
                quantity[i] = input.readInt();
            }
            Map<String, Integer> count = new TreeMap<>();
            double total = 0;
            for (int i = 0; i < n; i++) {
                total += amount[i] * quantity[i];
                count.merge(category[i], 1, Integer::sum);
            }
            String best = null;
            for (var e : count.entrySet()) if (best == null || e.getValue() > count.get(best)) best = e.getKey();
            output.writeUTF(String.format(Locale.US, "category=%s;total=%.2f;records=%d", best, total, n));
            output.flush();
        }
    }
}
