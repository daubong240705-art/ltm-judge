package UDP;

public final class Book implements java.io.Serializable {
    private static final long serialVersionUID = 20251107L;
    public final String id;
    public final String title;
    public final String author;
    public final String isbn;
    public final String publishDate;

    public Book(String id, String title, String author, String isbn, String publishDate) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishDate = publishDate;
    }
}
