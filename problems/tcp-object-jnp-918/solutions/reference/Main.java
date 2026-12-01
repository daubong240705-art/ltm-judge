import TCP.Customer;
import java.io.*;
import java.net.Socket;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1");
        String identity = System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode");
        try (var socket = new Socket(host, 2209)) {
            var output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            var input = new ObjectInputStream(socket.getInputStream());
            output.writeObject(identity);
            output.flush();
            var value = (Customer) input.readObject();
            String[] w = value.name.trim().toLowerCase().split("\\s+");
            StringBuilder name = new StringBuilder(w[w.length - 1].toUpperCase()).append(",");
            StringBuilder user = new StringBuilder();
            for (int i = 0; i < w.length - 1; i++) {
                name.append(' ').append(Character.toUpperCase(w[i].charAt(0))).append(w[i].substring(1));
                user.append(w[i].charAt(0));
            }
            user.append(w[w.length - 1]);
            String[] d = value.dayOfBirth.split("-");
            var result = new Customer(value.id, value.code, name.toString(), d[1] + "/" + d[0] + "/" + d[2], user.toString());
            output.writeObject(result);
            output.flush();
        }
    }
}
