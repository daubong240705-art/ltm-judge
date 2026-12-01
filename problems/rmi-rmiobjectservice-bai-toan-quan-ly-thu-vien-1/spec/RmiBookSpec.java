package judge;

import java.util.*;
import RMI.Book;

final class RmiBookSpec implements ProblemSpec {
    @Override public TestData generate(Random random) {
        String id = "B" + random.nextInt(10000);
        return new TestData(Map.of("input", new Book(id, List.of("Pride and Prejudice", "The Great Gatsby", "Network Programming").get(random.nextInt(3)), List.of("Jane Austen", "Nguyen Van nAM", "Scott Fitzgerald").get(random.nextInt(3)), random.nextInt(1800, 2027), random.nextInt(1, 1200))));
    }

    @Override public ExpectedData expected(TestData data) {
        var input = (Book) data.bindings().get("input");
        var result = new Book(input.getId(), input.getTitle(), input.getAuthor(), input.getYearPublished(), input.getPageCount());
        String author = input.getAuthor().strip();
        String initials = "" + author.charAt(0) + author.charAt(author.lastIndexOf(' ') + 1);
        result.setCode(initials.toUpperCase(Locale.ROOT) + String.format(Locale.ROOT, "%02d%d%03d", 
                input.getYearPublished() % 100, input.getTitle().trim().length(), input.getPageCount()));
        return new ExpectedData(Map.of("result", result));
    }

    @Override public Set<String> checkers() { return Set.of("object"); }

    @Override public boolean check(String name, Object actual, Object expected) {
        if (!(actual instanceof Book submitted)) return false;
        var wanted = (Book) expected;
        return Objects.equals(submitted.getId(), wanted.getId())
                && Objects.equals(submitted.getTitle(), wanted.getTitle())
                && Objects.equals(submitted.getAuthor(), wanted.getAuthor())
                && submitted.getYearPublished() == wanted.getYearPublished()
                && submitted.getPageCount() == wanted.getPageCount()
                && Objects.equals(submitted.getCode(), wanted.getCode());
    }
}
