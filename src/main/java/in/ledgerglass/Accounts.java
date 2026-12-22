package in.ledgerglass;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface Accounts extends JpaRepository<Credential,Integer> {
    @Query(value="select c.* from credentials c join members m on m.lg_id=c.member_id where m.lg_email=:email and m.lg_role=:role",nativeQuery=true)
    Optional<Credential> lookup(@Param("email") String email,@Param("role") String role);
}
