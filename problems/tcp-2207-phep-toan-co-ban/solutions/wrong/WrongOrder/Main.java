package practice;

import java.io.*;
import java.net.Socket;

public class Main {
    public static void main(String[] args) throws Exception {
        try (var socket = new Socket(System.getenv().getOrDefault("SELFTEST_HOST", "127.0.0.1"), 2207)) {
            var output = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            var input = new DataInputStream(socket.getInputStream());
            output.writeUTF(System.getenv("SELFTEST_ID"));
            output.flush();
            int first = input.readInt(), second = input.readInt();
            int left = first, right = second;
            while (right != 0) {
                int remainder = left % right;
                left = right;
                right = remainder;
            }
            output.writeInt(first + second);
            output.writeInt(first / left * second);
            output.writeInt(first + second);
            output.writeInt(first * second);
            output.flush();
        }
    }
}
