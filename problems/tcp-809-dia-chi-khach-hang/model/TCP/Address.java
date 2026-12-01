package TCP;

public final class Address implements java.io.Serializable {
    private static final long serialVersionUID = 20180801L;
    public final int id;
    public final String code;
    public final String addressLine;
    public final String city;
    public final String postalCode;

    public Address(int id, String code, String addressLine, String city, String postalCode) {
        this.id = id;
        this.code = code;
        this.addressLine = addressLine;
        this.city = city;
        this.postalCode = postalCode;
    }
}
