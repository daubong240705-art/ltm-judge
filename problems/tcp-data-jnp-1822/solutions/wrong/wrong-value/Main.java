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
            double sum = 0, min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
            for (double v : a) { sum += v; min = Math.min(min, v); max = Math.max(max, v); }
            double trimmed = (sum - min - max) / (n - 2);
            double average = sum / n, squares = 0;
            for (double v : a) squares += (v - average) * (v - average);
            double stddev = Math.sqrt(squares / (n - 1));
            int outliers = 0;
            for (double v : a) if (v > average + stddev) outliers++;
            output.writeUTF(String.format(Locale.US, "trimmedAvg=%.2f;stddev=%.2f;outliers=%d", trimmed, stddev, outliers));
            output.flush();
        }
    }
}
