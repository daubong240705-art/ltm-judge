package samples;

import judge.ProblemSpec;
import UDP.Book;
import java.util.*;

public final class Udp2209ChuanHoaThongTinSach implements ProblemSpec {
    public TestData generate(Random random) {
        byte[] request = new byte[8];
        random.nextBytes(request);
        return new TestData(Map.of("request", request, "input", new Book("B" + random.nextInt(1, 900), "nETwork proGRAMMING", "nguYEN VAN NAM", "2485368573116", "2007-05-16")));
    }
    public ExpectedData expected(TestData test) {
        return new ExpectedData(Map.of("result", solve((Book) test.bindings().get("input"))));
    }
    static Book solve(Book value) {
        String title = titles(value.title);
        String[] names = value.author.strip().split(" +", 2);
        String author = names[0].toUpperCase(Locale.ROOT) + ", " + titles(names[1]);
        String isbn = value.isbn.replaceFirst("^(...)(.)(..)(......)(.)$", "$1-$2-$3-$4-$5");
        String[] date = value.publishDate.split("-");
        return new Book(value.id, title, author, isbn, date[1] + "/" + date[0]);
    }
    static String title(String word) {
        return word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1).toLowerCase(Locale.ROOT);
    }
    static String titles(String text) {
        return Arrays.stream(text.strip().split("\\s+")).map(Udp2209ChuanHoaThongTinSach::title).collect(java.util.stream.Collectors.joining(" "));
    }
    public Set<String> checkers() { return Set.of("fields"); }
    public boolean check(String name, Object actual, Object expected) {
        return actual instanceof Book left && expected instanceof Book right && Objects.equals(left.id, right.id) && Objects.equals(left.title, right.title) && Objects.equals(left.author, right.author) && Objects.equals(left.isbn, right.isbn) && Objects.equals(left.publishDate, right.publishDate);
    }
}
