package in.ledgerglass;

import jakarta.persistence.*;

@Entity
@Table(name="credentials")
public class Credential {
    @Id @Column(name="member_id") public Integer memberId;
    @Column(name="password_hash") public String hash;
    @Column(name="token_version") public int version;
    protected Credential(){}
    Credential(int id,String hash){memberId=id;this.hash=hash;}
}
