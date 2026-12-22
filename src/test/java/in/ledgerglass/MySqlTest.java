package in.ledgerglass;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:mysql://127.0.0.1:${MYSQL_PORT:3306}/ledgerglass_test?allowPublicKeyRetrieval=true&sslMode=PREFERRED","IMPORT_FILE="})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named="RUN_MYSQL_TESTS",matches="true")
class MySqlTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired EntityManager em;
    String send(String op,String token,Map<String,String> body,int code) throws Exception{
        var req=post("/api/"+op).contentType("application/json").content(mapper.writeValueAsBytes(body));
        if(token!=null)req.header("Authorization","Bearer "+token);
        return mvc.perform(req).andExpect(status().is(code)).andReturn().getResponse().getContentAsString();
    }
    String login(String role) throws Exception{
        return mapper.readTree(send("login",null,Map.of("role",role,"email",role.toLowerCase(java.util.Locale.ROOT)+"@demo.in","password","Glass@123"),200)).get("token").asText();
    }
    @Test @Transactional void approvalPersists() throws Exception{
        send("state",null,Map.of(),401);
        String employee=login("Employee"),manager=login("Manager"),finance=login("Finance"),admin=login("Admin");
        assertEquals(12,mapper.readTree(send("state",admin,Map.of(),200)).get("apps").size());
        assertEquals(4,mapper.readTree(send("state",manager,Map.of(),200)).get("apps").size());
        send("request",employee,Map.of("id","5","reason","Planning"),200);
        em.flush();em.clear();
        send("review",manager,Map.of("id","4","status","Approved"),200);
        em.flush();em.clear();
        assertEquals(3,mapper.readTree(send("state",employee,Map.of(),200)).get("seats").size());
        send("budget",finance,Map.of("id","1","budget","85000"),200);
        send("logout",employee,Map.of(),200);
        em.flush();em.clear();
        send("state",employee,Map.of(),401);
    }
}
