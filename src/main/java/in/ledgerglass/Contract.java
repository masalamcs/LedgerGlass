package in.ledgerglass;

public class Contract {
    public int id;
    public String name;
    public String plan;
    public int dept;
    public int price;
    public int seats;
    public String cycle;
    public String renewal;
    public boolean active;

    public Contract() {}
    public Contract(int id, String name, String plan, int dept, int price, int seats, String cycle, String renewal, boolean active) {
        this.id = id;
        this.name = name;
        this.plan = plan;
        this.dept = dept;
        this.price = price;
        this.seats = seats;
        this.cycle = cycle;
        this.renewal = renewal;
        this.active = active;
    }
}
