package ma.enset.ebankservice;

import ma.enset.ebankservice.entities.BankAccount;
import ma.enset.ebankservice.repository.BankAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@org.springframework.context.annotation.Import(ma.enset.security.SecurityConfig.class)
@EnableFeignClients
public class EbankServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EbankServiceApplication.class, args);
    }

    // Transmet le jeton de l'appelant à customer-service
    @Bean
    feign.RequestInterceptor tokenRelay() {
        return request -> {
            if (org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication()
                    instanceof org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken auth)
                request.header("Authorization", "Bearer " + auth.getToken().getTokenValue());
        };
    }

    @Bean
    CommandLineRunner commandLineRunner(BankAccountRepository repository){
        return args -> {
            for (int i=1;i<=3;i++){
                for (int j=0;j<5;j++){
                    repository.save(BankAccount.builder()
                            .id(java.util.UUID.randomUUID().toString())
                            .createdAt(new java.util.Date())
                            .type(Math.random() > 0.5
                                    ? "CURRENT-ACCOUNT"
                                    : "SAVING-ACCOUNT")
                            .balance(1000 + Math.random() * 60000)
                            .customerId((long) i)
                            .build());
                }
            }
        };
    }

}
