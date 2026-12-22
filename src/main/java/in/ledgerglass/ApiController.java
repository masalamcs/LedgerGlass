package in.ledgerglass;

import java.util.Map;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.dao.DataIntegrityViolationException;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final LedgerService service;
    ApiController(LedgerService service){this.service=service;}
    @PostMapping("/login")
    public Map<String,String> login(@RequestBody Map<String,String> body){return service.login(body);}
    @PostMapping("/{operation}")
    public Map<String,Object> operation(@PathVariable("operation") String operation,
            @AuthenticationPrincipal Jwt jwt,@RequestBody Map<String,String> body){
        return service.handle(jwt,operation,body);
    }
    @ExceptionHandler(Ledger.Failure.class)
    ResponseEntity<?> failure(Ledger.Failure e){
        return ResponseEntity.status(e.code).body(Map.of("error",e.getMessage()));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> conflict(){
        return ResponseEntity.status(409).body(Map.of("error","Conflicting records. Refresh and try again."));
    }
}

@Controller
class Pages {
    @GetMapping({"/","/login","/dashboard","/subscriptions","/optimization","/renewals","/budgets","/requests","/people","/activity"})
    String shell(){return "forward:/index.html";}
}
