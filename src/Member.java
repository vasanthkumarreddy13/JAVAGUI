import java.io.Serializable;

/** Represents a library member who can hold or reserve books. */
public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;

    public Member(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public String toCsv() { return id + "," + name.replace(",", ";"); }

    public static Member fromCsv(String line) {
        String[] p = line.split(",", -1);
        return new Member(p[0], p[1].replace(";", ","));
    }

    @Override
    public String toString() { return name + " (" + id + ")"; }
}
