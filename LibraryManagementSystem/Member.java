import java.io.Serializable;

/**
 * Represents a library member/patron.
 */
public class Member implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DELIM = "~";

    private String id;
    private String name;
    private String email;
    private String phone;

    public Member(String id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    public String toFileLine() {
        return String.join(DELIM, id, name, email, phone);
    }

    public static Member fromFileLine(String line) {
        String[] p = line.split(DELIM, -1);
        return new Member(p[0], p[1], p[2], p[3]);
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-25s | %-25s | %-12s", id, name, email, phone);
    }
}
