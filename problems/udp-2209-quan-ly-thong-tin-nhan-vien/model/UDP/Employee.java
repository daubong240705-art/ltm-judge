package UDP;

public final class Employee implements java.io.Serializable {
    private static final long serialVersionUID = 20261107L;
    public final String id;
    public final String name;
    public final double salary;
    public final String hireDate;

    public Employee(String id, String name, double salary, String hireDate) {
        this.id = id;
        this.name = name;
        this.salary = salary;
        this.hireDate = hireDate;
    }
}
