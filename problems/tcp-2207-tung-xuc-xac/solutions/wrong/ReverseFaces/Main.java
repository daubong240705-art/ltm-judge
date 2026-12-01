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
            var n = input.readInt();
            List<Integer> rolls = new ArrayList<>();
            for (int index = 0; index < n; index++) rolls.add(input.readInt());
            var result = solve(n, rolls);
            for (var value : result.probabilities()) output.writeFloat(value);
            output.flush();
        }
    }
    record Result(List<Float> probabilities) {}
    static Result solve(int n, List<Integer> rolls) {
        int[] frequency = new int[6];
        for (int roll : rolls) frequency[roll - 1]++;
        var probabilities = new ArrayList<Float>();
        for (int count : frequency) probabilities.add((float) count / n);
        return new Result(probabilities.reversed());
    }
}
