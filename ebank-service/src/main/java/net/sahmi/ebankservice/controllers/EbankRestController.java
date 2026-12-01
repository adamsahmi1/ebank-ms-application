package net.sahmi.ebankservice.controllers;

import net.sahmi.ebankservice.entities.BankAccount;
import net.sahmi.ebankservice.service.EbankService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EbankRestController {
    private final EbankService ebankService;
    public EbankRestController(EbankService ebankService) {
        this.ebankService = ebankService;
    }
    @GetMapping("/accounts")
    @McpTool(name = "getAllBankAccounts", description = "Get all bank accounts")
    public List<BankAccount> accounts() { return ebankService.getAllBankAccounts(); }
    @GetMapping("/accounts/{id}")
    @McpTool(name = "getBankAccountById", description = "Find a bank account by id")
    public BankAccount accountById(@PathVariable @McpToolParam(description = "Bank account id") String id) { return ebankService.getBankAccountById(id); }
    @PostMapping("/accounts")
    @McpTool(name = "save", description = "Save a new bank account")
    public BankAccount save(@RequestBody @McpToolParam(description = "Bank account to save (balance, type, customerId)") BankAccount bankAccount) { return ebankService.save(bankAccount); }
}