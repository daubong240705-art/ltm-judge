package UDP;

public final class Customer implements java.io.Serializable {
    private static final long serialVersionUID = 20151107L;
    public final String id;
    public final String code;
    public final String name;
    public final String dayOfBirth;
    public final String userName;

    public Customer(String id, String code, String name, String dayOfBirth, String userName) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.dayOfBirth = dayOfBirth;
        this.userName = userName;
    }
}
