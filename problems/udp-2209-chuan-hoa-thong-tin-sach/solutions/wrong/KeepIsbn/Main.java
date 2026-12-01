import UDP.Book;
import java.io.*;
import java.net.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName(host), 2209);
            byte[] login = (";" + identity).getBytes(UTF_8);
            socket.send(new DatagramPacket(login, login.length));
            var packet = new DatagramPacket(new byte[65507], 65507);
            socket.receive(packet);
            var bytes = new ByteArrayInputStream(packet.getData(), packet.getOffset() + 8, packet.getLength() - 8);
            var input = new ObjectInputStream(bytes);
            var value = (Book) input.readObject();
            var response = new ByteArrayOutputStream();
            response.write(packet.getData(), packet.getOffset(), 8);
            try (var output = new ObjectOutputStream(response)) {
                output.writeObject(solve(value));
            }
            byte[] payload = response.toByteArray();
            socket.send(new DatagramPacket(payload, payload.length));
        }
    }
    static Book solve(Book value) {
        String title = titles(value.title);
        String[] names = value.author.strip().split(" +", 2);
        String author = names[0].toUpperCase(Locale.ROOT) + ", " + titles(names[1]);
        String isbn = value.isbn.replaceFirst("^(...)(.)(..)(......)(.)$", "$1-$2-$3-$4-$5");
        String[] date = value.publishDate.split("-");
        return new Book(value.id, title, author, value.isbn, date[1] + "/" + date[0]);
    }
    static String title(String word) {
        return word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT);
    }
    static String titles(String text) {
        return Arrays.stream(text.strip().split("\\s+")).map(Main::title).collect(java.util.stream.Collectors.joining(" "));
    }
}
