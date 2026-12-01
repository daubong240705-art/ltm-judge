import RMI.ObjectService;
import RMI.BookX;

public class Main {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("SELFTEST_HOST", "localhost");
        String[] identity = System.getenv("SELFTEST_ID").split(";", 2);
        String student = identity[0], code = identity[1];
        var registry = java.rmi.registry.LocateRegistry.getRegistry(host, 1099);
        var service = (ObjectService) registry.lookup("RMIObjectService");
        var input = (BookX) service.requestObject(student, code);
        String author = input.getAuthor().strip();
        String year = String.valueOf(input.getYearPublished());
        input.setCode("" + author.charAt(0) + author.charAt(author.length() - 1) + year.substring(year.length() - 2)
                + input.getGenre().strip().length() + input.getTitle().length() % 10);
        service.submitObject(student, code, input);
    }
}
