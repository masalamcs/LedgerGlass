package in.ledgerglass;

public class Member {
    public int id;
    public String name;
    public String email;
    public String role;
    public int dept;

    public Member() {}
    public Member(int id, String name, String email, String role, int dept) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.dept = dept;
    }
}
