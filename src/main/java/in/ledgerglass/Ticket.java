package in.ledgerglass;

public class Ticket {
    public int id;
    public int app;
    public int person;
    public String reason;
    public String created;
    public String status;
    public Integer reviewer;

    public Ticket() {}
    public Ticket(int id, int app, int person, String reason, String created, String status, Integer reviewer) {
        this.id = id;
        this.app = app;
        this.person = person;
        this.reason = reason;
        this.created = created;
        this.status = status;
        this.reviewer = reviewer;
    }
}
