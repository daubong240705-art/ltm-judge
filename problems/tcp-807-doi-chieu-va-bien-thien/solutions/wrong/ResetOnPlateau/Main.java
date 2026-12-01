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
            var numbers = input.readUTF();
            var result = solve(numbers);
            output.writeInt(result.turns());
            output.writeInt(result.variation());
            output.flush();
        }
    }
    record Result(int turns, int variation) {}
    static Result solve(String numbers) {
        int[] values = Arrays.stream(numbers.split(",")).mapToInt(Integer::parseInt).toArray();
        int previous = 0, turns = 0, variation = 0;
        for (int index = 1; index < values.length; index++) {
            int delta = values[index] - values[index - 1];
            int direction = Integer.signum(delta);
            if (direction == 0) { previous = 0; continue; }
            if (previous != 0 && previous != direction) turns++;
            previous = direction;
            variation += Math.abs(delta);
        }
        return new Result(turns, variation);
    }
}
