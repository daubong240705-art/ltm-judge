import TCP.Student;
import java.io.*;
import java.net.*;
import java.util.*;
import static java.nio.charset.StandardCharsets.UTF_8;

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
            output.writeObject(solve(value));
            output.flush();
        }
    }
    static Student solve(Student value) {
        float gpa = Math.round(value.gpa);
        String grade = gpa >= 3.7f ? "A" : gpa >= 3.0f ? "B" : gpa >= 2.0f ? "C" : gpa >= 1.0f ? "D" : "F";
        return new Student(value.id, value.code, grade, gpa);
    }
}
