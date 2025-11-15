package com.example.banking_api.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.banking_api.entity.Account;
import com.example.banking_api.repository.AccountRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    public Account create(Account account) {
        if (account.getOpenedDate() == null) {
            account.setOpenedDate(LocalDate.now());
        }
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        return accountRepository.save(account);
    }

    public Account update(Long id, Account updated) {
        Account acc = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        acc.setTransactionLimit(updated.getTransactionLimit());
        acc.setBalance(updated.getBalance());
        return accountRepository.save(acc);
    }

    public void delete(Long id) {
        accountRepository.deleteById(id);
    }

    public Account getById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    public List<Account> getAll() {
        return accountRepository.findAll();
    }
}
