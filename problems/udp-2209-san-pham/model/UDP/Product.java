package UDP;

import java.io.Serializable;
import java.util.Objects;

public final class Product implements Serializable {
    private static final long serialVersionUID = 20161107L;
    public final String id;
    public final String code;
    public final String name;
    public final int quantity;

    public Product(String id, String code, String name, int quantity) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.quantity = quantity;
    }

    @Override public boolean equals(Object other) {
        return other instanceof Product product && Objects.equals(id, product.id) && Objects.equals(code, product.code) && Objects.equals(name, product.name) && quantity == product.quantity;
    }
    @Override public int hashCode() { return Objects.hash(id, code, name, quantity); }
    @Override public String toString() { return "Product" + java.util.Arrays.asList(id, code, name, quantity); }
}
