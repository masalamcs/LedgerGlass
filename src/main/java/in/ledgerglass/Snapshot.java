package in.ledgerglass;

public class Snapshot {
    public String id;
    public String month;
    public int app;
    public int dept;
    public long cost;

    public Snapshot() {}
    public Snapshot(String id, String month, int app, int dept, long cost) {
        this.id = id;
        this.month = month;
        this.app = app;
        this.dept = dept;
        this.cost = cost;
    }
}
