package net.sahmi.ebankservice.feign;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import net.sahmi.ebankservice.medel.Customer;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service")
public interface CustomerRestClient {
    @GetMapping("/customers/{id}")
    @CircuitBreaker(name = "customerService", fallbackMethod = "getDefaultCustomer")
    Customer getCustomerById(@PathVariable Long id);

    // l'id vient d'abord (paramètre de la méthode), puis l'exception : l'ordre est obligatoire
    default Customer getDefaultCustomer(Long id, Exception e) {
        return Customer.builder().id(id).name("Not Available").email("Not Available").build();
    }
}