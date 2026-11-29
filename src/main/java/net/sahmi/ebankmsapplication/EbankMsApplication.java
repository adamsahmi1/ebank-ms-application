package net.sahmi.ebankmsapplication;

import net.sahmi.ebankmsapplication.entities.Customer;
import net.sahmi.ebankmsapplication.service.CustomerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class EbankMsApplication {

    public static void main(String[] args) {
        SpringApplication.run(EbankMsApplication.class, args);
    }
    @Bean
    CommandLineRunner start(CustomerService customerService) {
        return args -> {
            List<String> names = List.of("Mohammed", "Iman", "Yassin");
            names.forEach(name ->
                        customerService.saveCustomer(Customer.builder()
                                .name(name).email(name + "@gmail.com")
                            .build()));
        };
    }
}

