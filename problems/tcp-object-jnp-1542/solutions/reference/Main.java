import TCP.Student;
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
            var value = (Student) input.readObject();
            double gpa = value.gpa;
            String letter = gpa >= 3.6 ? "A" : gpa >= 3.2 ? "B" : gpa >= 2.5 ? "C" : gpa >= 2.0 ? "D" : "F";
            var result = new Student(value.id, value.code.toUpperCase(), letter, value.gpa);
            output.writeObject(result);
            output.flush();
        }
    }
}
