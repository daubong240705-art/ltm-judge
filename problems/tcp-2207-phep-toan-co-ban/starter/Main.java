package practice;

import java.io.*;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws Exception {
        try (var socket = new Socket(System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1"), 2207)) {
            var output = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            var input = new DataInputStream(socket.getInputStream());
            output.writeUTF(System.getenv().getOrDefault("SELFTEST_ID", "studentCode;qCode"));
            output.flush();
            int first = input.readInt(), second = input.readInt();
            throw new UnsupportedOperationException("Chưa xử lý dữ liệu.");
        }
    }
}
