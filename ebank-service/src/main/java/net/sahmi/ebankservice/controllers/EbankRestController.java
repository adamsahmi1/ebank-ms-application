package net.sahmi.ebankservice.controllers;

import net.sahmi.ebankservice.entities.BankAccount;
import net.sahmi.ebankservice.service.EbankService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EbankRestController {
    private final EbankService ebankService;
    public EbankRestController(EbankService ebankService) {
        this.ebankService = ebankService;
    }
    @GetMapping("/accounts")
    public List<BankAccount> accounts() { return ebankService.getAllBankAccounts(); }
    @GetMapping("/accounts/{id}")
    public BankAccount accountById(@PathVariable String id) { return ebankService.getBankAccountById(id); }
    @PostMapping("/accounts")
    public BankAccount save(@RequestBody BankAccount bankAccount) { return ebankService.save(bankAccount); }
}
