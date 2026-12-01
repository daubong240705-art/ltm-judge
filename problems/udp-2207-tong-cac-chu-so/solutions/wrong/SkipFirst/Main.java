import java.net.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {
    public static void main(String[] args) throws Exception {
        try (var socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName(System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1")), 2207);
            send(socket, ";" + System.getenv("SELFTEST_ID"));
            var packet = new DatagramPacket(new byte[65507], 65507);
            socket.receive(packet);
            String[] parts = new String(packet.getData(), packet.getOffset(), packet.getLength(), UTF_8).split(";", -1);
            int sum = parts[1].chars().skip(1).map(digit -> digit - '0').sum();
            send(socket, parts[0] + ";" + sum);
        }
    }
    private static void send(DatagramSocket socket, String text) throws Exception {
        byte[] bytes = text.getBytes(UTF_8);
        socket.send(new DatagramPacket(bytes, bytes.length));
    }
}
