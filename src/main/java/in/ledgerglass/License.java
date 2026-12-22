package in.ledgerglass;

public class License {
    public String id;
    public int app;
    public int person;
    public String used;

    public License() {}
    public License(String id, int app, int person, String used) {
        this.id = id;
        this.app = app;
        this.person = person;
        this.used = used;
    }
}
