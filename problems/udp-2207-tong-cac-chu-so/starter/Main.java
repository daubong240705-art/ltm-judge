import java.net.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {
    public static void main(String[] args) throws Exception {
        try (var socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName(System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1")), 2207);
            send(socket, ";" + System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode"));
            var packet = new DatagramPacket(new byte[65507], 65507);
            socket.receive(packet);
            String[] parts = new String(packet.getData(), packet.getOffset(), packet.getLength(), UTF_8).split(";", -1);
            throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
        }
    }
    private static void send(DatagramSocket socket, String text) throws Exception {
        byte[] bytes = text.getBytes(UTF_8);
        socket.send(new DatagramPacket(bytes, bytes.length));
    }
}
