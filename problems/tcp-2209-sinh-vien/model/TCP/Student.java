package TCP;

public final class Student implements java.io.Serializable {
    private static final long serialVersionUID = 20151107L;
    public final int id;
    public final String code;
    public final String gpaLetter;
    public final float gpa;

    public Student(int id, String code, String gpaLetter, float gpa) {
        this.id = id;
        this.code = code;
        this.gpaLetter = gpaLetter;
        this.gpa = gpa;
    }
}
