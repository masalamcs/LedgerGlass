package in.ledgerglass;

public class Event {
    public int id;
    public int actor;
    public String event;
    public String stamp;

    public Event() {}
    public Event(int id, int actor, String event, String stamp) {
        this.id = id;
        this.actor = actor;
        this.event = event;
        this.stamp = stamp;
    }
}
