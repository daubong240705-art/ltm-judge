import RMI.ObjectService;
import RMI.Book;
import java.util.Locale;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "localhost");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        var input = (Book) service.requestObject(student, code);
        String[] authors = input.getAuthor().trim().split("\\s+");
        char first = Character.toUpperCase(authors[0].charAt(0));
        char last = Character.toUpperCase(authors[authors.length - 1].charAt(0));
        input.setCode(String.format(Locale.ROOT, "%c%c%02d%d%03d", first, last, input.getYearPublished() % 100,
                input.getTitle().trim().length(), input.getPageCount()));
        service.submitObject(student, code, input);
    }
}
