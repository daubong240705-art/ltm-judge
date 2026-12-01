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
        throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
    }
}
