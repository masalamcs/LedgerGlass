package in.ledgerglass;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.ApplicationRunner;

@SpringBootApplication
public class LedgerGlassApplication {
    public static void main(String[] args){
        SpringApplication.run(LedgerGlassApplication.class,args);
    }
    @Bean ApplicationRunner initialize(LedgerService service){
        return args -> service.initialize();
    }
}
