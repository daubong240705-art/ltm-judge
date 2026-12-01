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
            int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
            long sum = 0;
            for (int v : a) { min = Math.min(min, v); max = Math.max(max, v); sum += v; }
            output.writeUTF(max + ";" + min + ";" + sum);
            output.flush();
        }
    }
}
