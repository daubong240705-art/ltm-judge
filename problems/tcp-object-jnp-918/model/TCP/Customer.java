package TCP;

public final class Customer implements java.io.Serializable {
    private static final long serialVersionUID = 20170711L;
    public final int id;
    public final String code;
    public final String name;
    public final String dayOfBirth;
    public final String userName;
    public Customer(int id, String code, String name, String dayOfBirth, String userName) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.dayOfBirth = dayOfBirth;
        this.userName = userName;
    }
    @Override public String toString() { return "Customer{id=" + id + ", code=" + code + ", name=" + name + ", dayOfBirth=" + dayOfBirth + ", userName=" + userName + "}"; }
}
