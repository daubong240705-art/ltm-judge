package TCP;

import java.io.Serializable;
import java.util.Objects;

public final class Product implements Serializable {
    private static final long serialVersionUID = 20231107L;
    public final int id;
    public final int discount;
    public final double price;
    public final String name;

    public Product(int id, int discount, double price, String name) {
        this.id = id;
        this.discount = discount;
        this.price = price;
        this.name = name;
    }

    @Override public boolean equals(Object other) {
        return other instanceof Product product && id == product.id && discount == product.discount && Double.compare(price, product.price) == 0 && Objects.equals(name, product.name);
    }
    @Override public int hashCode() { return Objects.hash(id, discount, price, name); }
    @Override public String toString() { return "Product" + java.util.Arrays.asList(id, discount, price, name); }
}
