package judge;

import java.util.*;
import RMI.BookX;

final class RmiBookXSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String id = "B" + random.nextInt(10000);
        return new TestData(Map.of("input", new BookX(id, List.of("Pride and Prejudice", "A Study in Scarlet", "Network Programming").get(random.nextInt(3)), List.of("Mark Twain", "MaRy Shelley", "nguyen van nam").get(random.nextInt(3)), random.nextInt(1800, 2027), List.of("Fiction", "History", "Science").get(random.nextInt(3)))));
    }

    @Override public ExpectedData expected(TestData data) {
        var input = (BookX) data.bindings().get("input");
        var result = new BookX(input.getId(), input.getTitle(), input.getAuthor(), input.getYearPublished(), input.getGenre());
        String author = input.getAuthor().strip();
        result.setCode(String.format(Locale.ROOT, "%c%c%02d%d%d", author.charAt(0), author.charAt(author.length() - 1),
                input.getYearPublished() % 100, input.getGenre().trim().length(), input.getTitle().length() % 10));
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() { return Set.of("object"); }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof BookX submitted)) return false;
        var wanted = (BookX) expected;
        return Objects.equals(submitted.getId(), wanted.getId())
                && Objects.equals(submitted.getTitle(), wanted.getTitle())
                && Objects.equals(submitted.getAuthor(), wanted.getAuthor())
                && submitted.getYearPublished() == wanted.getYearPublished()
                && Objects.equals(submitted.getGenre(), wanted.getGenre())
                && Objects.equals(submitted.getCode(), wanted.getCode());
    }
}
