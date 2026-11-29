package net.sahmi.ebankservice.service;

import net.sahmi.ebankservice.entities.BankAccount;
import net.sahmi.ebankservice.repository.BankAccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EbankService {
    private final BankAccountRepository bankAccountRepository;
    public EbankService(BankAccountRepository bankAccountRepository) {
        this.bankAccountRepository = bankAccountRepository;
    }
    public List<BankAccount> getAllBankAccounts() { return bankAccountRepository.findAll(); }
    public BankAccount getBankAccountById(String id) {
        return bankAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

}