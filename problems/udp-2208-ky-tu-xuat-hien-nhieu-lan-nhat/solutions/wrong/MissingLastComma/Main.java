import java.net.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName(host), 2208);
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
        var count = new LinkedHashMap<Character,Integer>();
        for (char value : payload.toCharArray()) count.merge(value, 1, Integer::sum);
        char best = Collections.max(count.entrySet(), Map.Entry.comparingByValue()).getKey();
        var result = new StringBuilder().append(best).append(':');
        for (int index = 0; index < payload.length(); index++) if (payload.charAt(index) == best) result.append(index + 1).append(',');
        return result.substring(0, result.length() - 1);
    }
    static int[] numbers(String text) {
        return Arrays.stream(text.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }
    static String csv(int[] values) {
        return Arrays.stream(values).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(","));
    }
}
