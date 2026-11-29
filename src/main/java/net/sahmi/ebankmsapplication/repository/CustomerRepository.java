package net.sahmi.ebankmsapplication.repository;

import net.sahmi.ebankmsapplication.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
