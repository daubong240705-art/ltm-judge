package TCP;

public final class Laptop implements java.io.Serializable {
    private static final long serialVersionUID = 20150711L;
    public final int id;
    public final String code;
    public final String name;
    public final int quantity;
    public Laptop(int id, String code, String name, int quantity) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.quantity = quantity;
    }
    @Override public String toString() { return "Laptop{id=" + id + ", code=" + code + ", name=" + name + ", quantity=" + quantity + "}"; }
}
