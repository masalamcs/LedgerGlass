package in.ledgerglass;

import java.time.*;
import java.util.*;

/** Can also run with only a JDK. No database or frameworks required. */
public class CoreChecks {
    static int tests;
    static void expect(boolean ok){
        if(!ok)throw new AssertionError("Failed check "+(tests+1));
        tests++;
    }
    static void rejected(int code,Runnable command){
        try{command.run();throw new AssertionError("Should have failed");}
        catch(Ledger.Failure failure){expect(failure.code==code);}
    }
    static long total(Ledger l){
        return l.apps.stream().filter(a->a.active).mapToLong(a->(long)a.price*a.seats).sum();
    }
    public static void main(String[] args){
        Ledger l=new Ledger(LocalDate.of(2028,1,31));
        Demo.load(l);
        Member admin=l.user(1), finance=l.user(2), manager=l.user(3), employee=l.user(4);
        expect(total(l)==216760);
        expect(l.seats.size()==165);
        expect(l.apps.stream().mapToLong(a->(long)a.price*(a.seats-l.assigned(a.id))).sum()==23970);
        expect(((List<?>)l.state(manager).get("apps")).size()==4);
        expect(((List<?>)l.state(employee).get("seats")).size()==2);
        expect(((List<?>)l.state(finance).get("people")).isEmpty());
        expect(((List<?>)l.state(admin).get("history")).size()==11);
        rejected(403,()->l.execute(manager,"review",Map.of("id","1","status","Approved")));
        rejected(403,()->l.execute(employee,"budget",Map.of("id","1","budget","100")));
        rejected(403,()->l.execute(finance,"archive",Map.of("id","5")));
        var request=Map.of("id","5","reason","Sprint planning");
        l.execute(employee,"request",request);
        rejected(400,()->l.execute(employee,"request",request));
        var approval=Map.of("id","4","status","Approved");
        l.execute(manager,"review",approval);
        expect(l.owns(5,4)&&l.assigned(5)==16);
        expect(total(l)==216760);
        rejected(404,()->l.execute(manager,"review",approval));
        l.execute(employee,"used",Map.of("id","5"));
        l.execute(admin,"release",Map.of("id","5","person","4"));
        expect(!l.owns(5,4)&&total(l)==216760);
        var trim=Map.of("id","5","before","16","price","900","target","15");
        l.execute(admin,"trim",trim);
        expect(total(l)==215860);
        rejected(400,()->l.execute(admin,"trim",trim));
        l.execute(employee,"request",request);
        rejected(400,()->l.execute(manager,"review",Map.of("id","5","status","Approved")));
        expect(l.requests.getLast().status.equals("Pending"));
        l.execute(manager,"review",Map.of("id","5","status","Declined"));
        expect(l.requests.getLast().status.equals("Declined"));
        l.execute(finance,"budget",Map.of("id","1","budget","90000"));
        expect(l.teams.getFirst().budget==90000);
        var fields=new HashMap<>(Map.of("name","Test","plan","Plus","dept","1","seats","2","price","500","cycle","Monthly","renewal","2028-01-31"));
        l.execute(admin,"save",fields);
        expect(total(l)==216860);
        rejected(400,()->l.execute(admin,"save",fields));
        fields.put("id","13"); fields.put("price","600");
        l.execute(admin,"save",fields);
        expect(total(l)==217060);
        l.execute(finance,"renew",Map.of("id","13","renewal","2028-01-31"));
        expect(l.contract(13).renewal.equals("2028-02-29"));
        l.execute(admin,"archive",Map.of("id","13"));
        expect(total(l)==215860);
        System.out.println(tests+" core checks passed.");
    }
}
