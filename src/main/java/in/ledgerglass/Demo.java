package in.ledgerglass;

import java.time.LocalDate;
import java.util.Locale;

class Demo {
    static void load(Ledger db){
        LocalDate today=db.today;
        String[] teams={"Engineering","Design","Operations","Marketing","Sales"};
        int[] budgets={80000,44000,40000,26000,35000};
        for(int i=0;i<teams.length;i++)db.teams.add(new Team(i+1,teams[i],budgets[i]));
        String[] names={"Arjun Mehta","Sara Khan","Neha Rao","Kabir Ali"};
        String[] roles={"Admin","Finance","Manager","Employee"};
        for(int i=0;i<4;i++)db.members.add(new Member(i+1,names[i],roles[i].toLowerCase(Locale.ROOT)+"@demo.in",roles[i],i<2?3:1));
        String[] first="Isha Aman Riya Dev Zoya Rohan Asha Vikram Mira Farhan Anil Tara".split(" ");
        String[] last="Shah Singh Das Patel Bose".split(" ");
        for(int i=0;i<60;i++)db.members.add(new Member(i+5,first[i%12]+" "+last[i/12],"member"+i+"@demo.in","Employee",i%5+1));
        add(db,"Figma","Organization",2,1800,18,3,14);
        add(db,"Slack","Business+",3,650,42,5,37);
        add(db,"GitHub","Team",1,920,28,8,26);
        add(db,"Notion","Business",3,780,20,12,18);
        add(db,"Linear","Business",1,900,16,18,15);
        add(db,"Zoom","Workplace",5,1100,12,24,11);
        add(db,"Adobe CC","Teams",2,3200,5,42,5);
        add(db,"Datadog","Pro",1,2400,9,83,7);
        add(db,"HubSpot","Starter",5,1750,10,95,9);
        add(db,"Canva","Business",4,650,12,15,10);
        add(db,"Mailchimp","Standard",4,2900,4,71,4);
        add(db,"Vercel","Pro",1,1700,8,120,7);
        String day=today.minusDays(1).toString();
        db.requests.add(new Ticket(1,1,5,"Review mobile prototypes",day,"Pending",null));
        db.requests.add(new Ticket(2,8,6,"Monitor API latency",day,"Pending",null));
        db.requests.add(new Ticket(3,3,7,"Join the platform team",day,"Pending",null));
        db.log(1,"Imported 12 software contracts");
    }
    private static void add(Ledger db,String name,String plan,int dept,int price,int seats,int days,int count){
        int id=db.apps.size()+1;
        db.apps.add(new Contract(id,name,plan,dept,price,seats,days>30||id==1?"Annual":"Monthly",
            db.today.plusDays(days).toString(),true));
        for(int j=0;j<count;j++){
            int person=5+(j+id*3)%60;
            int age=j==0&&id%2==0?35+id:(j*3+id)%26;
            db.seats.add(new License(id+"-"+person,id,person,db.today.minusDays(age).toString()));
        }
        if(id==2||id==4)db.seats.add(new License(id+"-4",id,4,db.today.minusDays(2).toString()));
        LocalDate month=db.today.withDayOfMonth(1);
        for(double factor:new double[]{.93,.96,.84,.81,.88,.75,.71,.77,.64,.68,.57}){
            month=month.minusMonths(1);
            db.history.add(new Snapshot(month+"-"+id,month.toString(),id,dept,price*Math.max(1,(long)Math.rint(seats*factor))));
        }
    }
}
