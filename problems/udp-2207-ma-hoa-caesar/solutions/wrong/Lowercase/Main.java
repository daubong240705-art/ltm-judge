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
        int separator = payload.lastIndexOf(';');
        int shift = Integer.parseInt(payload.substring(separator + 1));
        var result = new StringBuilder();
        for (char value : payload.substring(0, separator).toCharArray()) {
            char base = value >= 'A' && value <= 'Z' ? 'A' : value >= 'a' && value <= 'z' ? 'a' : 0;
            result.append(base == 0 ? value : (char) (base + Math.floorMod(value - base - shift, 26)));
        }
        return result.toString().toLowerCase(Locale.ROOT);
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
