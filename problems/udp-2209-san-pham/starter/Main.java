import UDP.Product;
import java.io.*;
import java.net.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {
    public static void main(String[] args) throws Exception {
        try (var socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName(System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1")), 2209);
            byte[] identity = (";" + System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode")).getBytes(UTF_8);
            socket.send(new DatagramPacket(identity, identity.length));
            var packet = new DatagramPacket(new byte[65507], 65507);
            socket.receive(packet);
            var bytes = new ByteArrayInputStream(packet.getData(), packet.getOffset() + 8, packet.getLength() - 8);
            var product = (Product) new ObjectInputStream(bytes).readObject();
            throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
        }
    }
}
