package in.ledgerglass;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import java.io.IOException;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LedgerService {
    @PersistenceContext EntityManager em;
    private final Accounts accounts;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    @Value("${IMPORT_FILE:}") String importFile;
    public LedgerService(Accounts accounts,PasswordEncoder passwords,JwtEncoder encoder){
        this.accounts=accounts;this.passwords=passwords;this.encoder=encoder;
    }

    public record Backup(List<Team> teams,List<Member> members,List<Contract> apps,List<License> seats,
                         List<Ticket> requests,List<Snapshot> history,List<Event> audit){}

    @Transactional(rollbackFor=Exception.class)
    public void initialize() throws IOException {
        if(em.find(Team.class,1)!=null)return;
        Ledger db=new Ledger(LocalDate.now());
        if(importFile.isBlank())Demo.load(db);
        else {
            Backup data=new ObjectMapper().readValue(Path.of(importFile).toFile(),Backup.class);
            db.teams.addAll(data.teams());db.members.addAll(data.members());db.apps.addAll(data.apps());
            db.seats.addAll(data.seats());db.requests.addAll(data.requests());db.history.addAll(data.history());
            db.audit.addAll(data.audit());
            for(Contract a:db.apps)Ledger.check(db.assigned(a.id)<=a.seats,"Invalid snapshot capacity");
            db.log(1,"Imported local workspace snapshot");
        }
        for(List<?> list:List.of(db.teams,db.members,db.apps,db.seats,db.requests,db.history,db.audit)){
            list.forEach(em::persist);
            em.flush();
        }
        for(int i=1;i<=4;i++){
            db.user(i);
            em.persist(new Credential(i,passwords.encode("Glass@123")));
        }
    }

    @Transactional(readOnly=true)
    public Map<String,String> login(Map<String,String> body){
        String email=Ledger.field(body,"email",150),role=Ledger.field(body,"role",20);
        var credential=accounts.lookup(email,role).orElseThrow(LedgerService::invalid);
        if(!passwords.matches(Ledger.field(body,"password",70),credential.hash))throw invalid();
        Instant now=Instant.now();
        var claims=JwtClaimsSet.builder().issuer("ledgerglass").subject(credential.memberId.toString())
            .issuedAt(now).expiresAt(now.plusSeconds(28800)).claim("ver",credential.version).build();
        var header=JwsHeader.with(MacAlgorithm.HS256).build();
        return Map.of("token",encoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue());
    }
    static Ledger.Failure invalid(){return new Ledger.Failure(401,"Check your role, email and password or sign in again");}

    private <T> List<T> all(Class<T> type){
        return em.createQuery("select e from "+type.getSimpleName()+" e order by e.id",type).getResultList();
    }

    @Transactional
    public Map<String,Object> handle(Jwt jwt,String action,Map<String,String> body){
        // Serialize the small single-company demo before reading capacity or allocating IDs.
        em.find(Team.class,1,LockModeType.PESSIMISTIC_WRITE);
        int uid=Integer.parseInt(jwt.getSubject());
        Credential credential=accounts.findById(uid).orElseThrow(LedgerService::invalid);
        if(((Number)jwt.getClaim("ver")).intValue()!=credential.version)throw invalid();
        if(action.equals("logout")){
            credential.version++;
            return Map.of();
        }
        var db=new Ledger(LocalDate.now());
        db.teams.addAll(all(Team.class));db.members.addAll(all(Member.class));
        db.apps.addAll(all(Contract.class));db.seats.addAll(all(License.class));
        db.requests.addAll(all(Ticket.class));db.audit.addAll(all(Event.class));
        db.history.addAll(all(Snapshot.class));
        var oldSeats=new ArrayList<>(db.seats);
        db.rollMonths();
        Member actor=db.user(uid);
        if(!action.equals("state"))db.execute(actor,action,body);
        // Existing managed rows are dirty-checked by Hibernate at commit.
        for(License seat:oldSeats)if(!db.seats.contains(seat))em.remove(seat);
        for(List<?> list:List.of(db.apps,db.seats,db.requests,db.audit,db.history))
            for(Object row:list)if(!em.contains(row))em.persist(row);
        return action.equals("state")?db.state(actor):Map.of();
    }
}
