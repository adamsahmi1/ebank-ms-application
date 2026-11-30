package net.sahmi.ebankservice;

import net.sahmi.ebankservice.entities.BankAccount;
import net.sahmi.ebankservice.service.EbankService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableFeignClients
public class EbankServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EbankServiceApplication.class, args);
    }
    @Bean
    CommandLineRunner start(EbankService ebankService) {
        return args -> {
            for (int i = 1; i <= 3; i++) {          // 3 clients
                for (int j = 1; j <= 5; j++) {      // 5 comptes chacun
                    ebankService.save(BankAccount.builder()
                            .type(Math.random() > 0.5 ? "CURRENT_ACCOUNT" : "SAVING_ACCOUNT")
                            .balance(1000 + Math.random() * 60000)
                            .customerId((long) i)
                            .build());
                }
            }
        };
    }
}
