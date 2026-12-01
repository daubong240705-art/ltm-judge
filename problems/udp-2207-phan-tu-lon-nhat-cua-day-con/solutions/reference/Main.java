import java.net.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName(host), 2207);
            byte[] login = (";" + identity).getBytes(UTF_8);
            socket.send(new DatagramPacket(login, login.length));
            var packet = new DatagramPacket(new byte[65507], 65507);
            socket.receive(packet);
            String response = new String(packet.getData(), packet.getOffset(), packet.getLength(), UTF_8);
            int separator = response.indexOf(';');
            byte[] reply = (response.substring(0, separator + 1) + solve(response.substring(separator + 1))).getBytes(UTF_8);
            socket.send(new DatagramPacket(reply, reply.length));
        }
    }
    static String solve(String payload) {
        String[] fields = payload.split(";", 3);
        int size = Integer.parseInt(fields[0]), window = Integer.parseInt(fields[1]);
        int[] values = numbers(fields[2]);
        var result = new StringJoiner(",");
        for (int start = 0; start <= size - window; start++) {
            int best = Integer.MIN_VALUE;
            for (int index = start; index < start + window; index++) best = Math.max(best, values[index]);
            result.add(Integer.toString(best));
        }
        return result.toString();
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
