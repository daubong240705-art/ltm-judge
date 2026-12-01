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
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = input.readInt();
            int sum = 0;
            for (int v : a) sum += v;
            float average = (float) sum / n, variance = 0;
            for (int v : a) variance += (v - average) * (v - average);
            variance /= (n - 1);
            output.writeInt(sum);
            output.writeFloat(average);
            output.writeFloat(variance);
            output.flush();
        }
    }
}
