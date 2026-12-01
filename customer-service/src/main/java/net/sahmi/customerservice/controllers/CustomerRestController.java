package net.sahmi.customerservice.controllers;

import net.sahmi.customerservice.entities.Customer;
import net.sahmi.customerservice.service.CustomerService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@RestController
public class CustomerRestController {
    private CustomerService customerService;

    public CustomerRestController(CustomerService customerService) {
        this.customerService = customerService;
    }
    @GetMapping("/customers")
    @McpTool(description = "Get all customers")
    public List<Customer> getAllCustomers(){
        return customerService.getAllCustomers();
    }
    @GetMapping("/customers/{id}")
    @McpTool(description = "Find a customer by id")
    public Customer findCustomerById(@PathVariable @McpToolParam(description = "Customer id") Long id){
        return  customerService.findCustomerById(id);
    }
    @PostMapping("/customers")
    @McpTool(description = "Save a new customer")
    public Customer saveCustomer(@RequestBody @McpToolParam(description = "Customer to save (name, email)") Customer customer){
        return customerService.saveCustomer(customer);
    }
}