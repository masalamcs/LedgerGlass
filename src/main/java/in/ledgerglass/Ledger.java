package in.ledgerglass;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Predicate;
import static java.util.Comparator.comparingInt;

/** Per-transaction domain model. No HTTP or persistence dependencies. */
public class Ledger {
    final List<Team> teams=new ArrayList<>();
    final List<Member> members=new ArrayList<>();
    final List<Contract> apps=new ArrayList<>();
    final List<License> seats=new ArrayList<>();
    final List<Ticket> requests=new ArrayList<>();
    final List<Event> audit=new ArrayList<>();
    final List<Snapshot> history=new ArrayList<>();
    final LocalDate today;
    public Ledger(LocalDate today){ this.today=today; }

    static class Failure extends RuntimeException {
        final int code;
        Failure(int status,String message){super(message);code=status;}
    }
    static void check(boolean ok,String msg){if(!ok)throw new Failure(400,msg);}
    static void allow(boolean ok){if(!ok)throw new Failure(403,"Permission denied");}
    static <T> T get(List<T> list,Predicate<T> match){
        return list.stream().filter(match).findFirst().orElseThrow(()->new Failure(404,"Record unavailable"));
    }
    Member user(int id){return get(members,m->m.id==id);}
    Contract contract(int id){return get(apps,a->a.id==id);}
    int assigned(int app){return (int)seats.stream().filter(l->l.app==app).count();}
    boolean owns(int app,int person){return seats.stream().anyMatch(l->l.app==app&&l.person==person);}
    boolean pending(int app){return requests.stream().anyMatch(r->r.app==app&&r.status.equals("Pending"));}
    static String field(Map<String,String> data,String key,int max){
        String value=Objects.toString(data.get(key),"").strip();
        check(!value.isBlank()&&value.length()<=max,"Check "+key);
        return value;
    }
    static int number(Map<String,String> data,String key){
        String s=field(data,key,8);
        check(s.matches("[0-9]{1,8}"),"Invalid "+key);
        int n=Integer.parseInt(s);
        check(n>0&&n<=10000000,"Invalid "+key);
        return n;
    }
    void log(int uid,String text){
        audit.add(new Event(audit.stream().mapToInt(e->e.id).max().orElse(0)+1,uid,text,
            LocalDateTime.now().withNano(0).toString().replace('T',' ')));
    }
    boolean visible(Member u,int dept){return !u.role.equals("Manager")||u.dept==dept;}

    Map<String,Object> state(Member u){
        boolean emp=u.role.equals("Employee"), admin=u.role.equals("Admin");
        Map<String,Object> out=new LinkedHashMap<>();
        out.put("today",today.toString());
        out.put("user",u);
        out.put("departments",teams.stream().filter(d->visible(u,d.id)).map(d->emp?
            (Object)Map.of("id",d.id,"name",d.name):d).toList());
        out.put("apps",apps.stream().filter(a->a.active&&visible(u,a.dept))
            .sorted(Comparator.comparing(a->a.renewal)).map(a->emp?
            (Object)Map.of("id",a.id,"name",a.name,"plan",a.plan,"dept",a.dept):a).toList());
        out.put("seats",seats.stream().filter(l->emp?l.person==u.id:visible(u,contract(l.app).dept))
            .sorted(Comparator.comparing(l->l.used)).map(l->Map.of("person",l.person,"app",l.app,
                "name",user(l.person).name,"used",l.used)).toList());
        out.put("requests",requests.stream().filter(r->emp?r.person==u.id:visible(u,contract(r.app).dept))
            .sorted(comparingInt((Ticket r)->r.id).reversed()).map(r->Map.of(
                "id",r.id,"app",r.app,"person",r.person,"reason",r.reason,"created",r.created,
                "status",r.status,"reviewerName",r.reviewer==null?"":user(r.reviewer).name,
                "requester",user(r.person).name,"software",contract(r.app).name)).toList());
        Map<String,Long> months=new TreeMap<>(Comparator.reverseOrder());
        if(!emp)for(Snapshot h:history)if(visible(u,h.dept))months.merge(h.month,h.cost,Long::sum);
        out.put("history",months.entrySet().stream().limit(11).map(e->Map.of("month",e.getKey(),"amount",e.getValue())).toList());
        out.put("people",admin?members:List.of());
        out.put("audit",admin||u.role.equals("Finance")?audit.stream().sorted(comparingInt((Event e)->e.id).reversed())
            .limit(200).map(e->Map.of("name",user(e.actor).name,"event",e.event,"stamp",e.stamp)).toList():List.of());
        return out;
    }

    void rollMonths(){
        var last=history.stream().map(h->h.month).max(String::compareTo);
        if(last.isEmpty())return;
        for(LocalDate m=LocalDate.parse(last.get()).plusMonths(1);m.isBefore(today.withDayOfMonth(1));m=m.plusMonths(1))
            for(Contract a:apps)if(a.active)history.add(new Snapshot(m+"-"+a.id,m.toString(),a.id,a.dept,(long)a.seats*a.price));
    }

    void execute(Member u,String action,Map<String,String> body){
        boolean admin=u.role.equals("Admin"), finance=admin||u.role.equals("Finance");
        if(action.equals("save")){
            allow(admin);
            save(u,body);
            return;
        }
        int id=number(body,"id");
        if(action.equals("budget")){
            allow(finance);
            Team team=get(teams,d->d.id==id);
            team.budget=number(body,"budget");
            log(u.id,team.name+" monthly budget set to ₹"+team.budget);
            return;
        }
        if(action.equals("review")){
            allow(admin||u.role.equals("Manager"));
            Ticket t=get(requests,r->r.id==id&&r.status.equals("Pending"));
            Contract app=contract(t.app);
            allow(visible(u,app.dept));
            check(app.active,"Archived contract");
            String status=field(body,"status",12);
            check(Set.of("Approved","Declined").contains(status),"Unknown decision");
            if(status.equals("Approved")){
                check(!owns(t.app,t.person),"Already assigned");
                check(assigned(t.app)<app.seats,"No seats available");
                seats.add(new License(t.app+"-"+t.person,t.app,t.person,today.toString()));
            }
            t.status=status;
            t.reviewer=u.id;
            log(u.id,status+" request #"+id+" for "+app.name);
            return;
        }
        Contract a=get(apps,x->x.id==id&&x.active);
        allow(visible(u,a.dept));
        String event;
        switch(action){
            case "request" -> {
                allow(u.role.equals("Employee"));
                check(!owns(id,u.id),"Already assigned");
                check(requests.stream().noneMatch(r->r.app==id&&r.person==u.id&&r.status.equals("Pending")),"Already pending");
                int next=requests.stream().mapToInt(r->r.id).max().orElse(0)+1;
                requests.add(new Ticket(next,id,u.id,field(body,"reason",300),today.toString(),"Pending",null));
                event="Requested "+a.name;
            }
            case "used" -> {
                get(seats,l->l.app==id&&l.person==u.id).used=today.toString();
                event="Recorded use of "+a.name;
            }
            case "release" -> {
                allow(admin);
                int person=number(body,"person");
                check(seats.removeIf(l->l.app==id&&l.person==person),"Seat already released");
                event="Released "+a.name+" for "+user(person).name;
            }
            case "trim" -> {
                allow(admin);
                int target=Math.max(1,assigned(id));
                check(target<a.seats&&target==number(body,"target")&&a.seats==number(body,"before")
                    &&a.price==number(body,"price"),"Contract changed. Refresh first.");
                event="Reduced "+a.name+" to "+target+" seats • projected ₹"+(long)(a.seats-target)*a.price+"/mo saved";
                a.seats=target;
            }
            case "renew" -> {
                allow(finance);
                check(a.renewal.equals(body.get("renewal")),"Refresh the renewal date");
                a.renewal=LocalDate.parse(a.renewal).plusMonths(a.cycle.equals("Annual")?12:1).toString();
                event="Renewed "+a.name+" through "+a.renewal;
            }
            case "archive" -> {
                allow(admin);
                check(!pending(id),"Resolve pending requests first");
                seats.removeIf(l->l.app==id);
                a.active=false;
                event="Archived "+a.name;
            }
            default -> throw new Failure(404,"Unknown operation");
        }
        log(u.id,event);
    }

    private void save(Member u,Map<String,String> body){
        String name=field(body,"name",60), plan=field(body,"plan",60), cycle=field(body,"cycle",10);
        int dept=number(body,"dept"),price=number(body,"price"),quantity=number(body,"seats");
        get(teams,d->d.id==dept);
        check(quantity<=10000,"Too many seats");
        check(Set.of("Monthly","Annual").contains(cycle),"Invalid billing cycle");
        LocalDate renewal;
        try{renewal=LocalDate.parse(field(body,"renewal",10));}
        catch(DateTimeParseException e){throw new Failure(400,"Invalid date");}
        check(!renewal.isBefore(today)&&!renewal.isAfter(today.plusYears(10)),"Choose a renewal within 10 years");
        boolean create=Objects.toString(body.get("id"),"").isBlank();
        int id=create?apps.stream().mapToInt(x->x.id).max().orElse(0)+1:number(body,"id");
        check(apps.stream().noneMatch(x->x.id!=id&&x.name.equalsIgnoreCase(name)),"Software name already exists");
        Contract a=create?new Contract():get(apps,x->x.id==id&&x.active);
        check(quantity>=assigned(id),"Release assigned seats first");
        check(create||dept==a.dept||!pending(id),"Resolve pending requests first");
        a.id=id; a.name=name; a.plan=plan; a.dept=dept; a.price=price; a.seats=quantity;
        a.cycle=cycle; a.renewal=renewal.toString(); a.active=true;
        if(create)apps.add(a);
        log(u.id,(create?"Added ":"Updated ")+name+" • "+quantity+" seats at ₹"+price+"/month each");
    }
}
