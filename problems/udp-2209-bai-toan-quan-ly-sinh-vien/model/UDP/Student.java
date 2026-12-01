package UDP;

public final class Student implements java.io.Serializable {
    private static final long serialVersionUID = 20171107L;
    public final String id;
    public final String code;
    public final String name;
    public final String email;

    public Student(String id, String code, String name, String email) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.email = email;
    }
}
