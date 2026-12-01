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
            double[] a = new double[n];
            for (int i = 0; i < n; i++) a[i] = input.readDouble();
            double sum = 0;
            for (double v : a) sum += v;
            double average = sum / n;
            double[] sorted = a.clone();
            Arrays.sort(sorted);
            double p95 = sorted[(int) Math.ceil(n * 0.95) - 1];
            int above = 0;
            for (double v : a) if (v > average) above++;
            output.writeUTF(String.format(Locale.US, "%.2f;%.2f;%d", average, p95, above));
            output.flush();
        }
    }
}
