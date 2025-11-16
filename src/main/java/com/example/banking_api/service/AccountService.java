package com.example.banking_api.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.example.banking_api.entity.Account;
import com.example.banking_api.entity.AccountStatus;
import com.example.banking_api.entity.AccountStatusHistory;
import com.example.banking_api.repository.AccountRepository;
import com.example.banking_api.repository.AccountStatusHistoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountStatusHistoryRepository historyRepository;

    @Cacheable("accounts")
    public List<Account> getAllAccounts() {
        System.out.println(">>> Fetching accounts from DATABASE (không từ cache)");
        return accountRepository.findAll();
    }
    public Account create(Account account) {
        if (account.getOpenedDate() == null) {
            account.setOpenedDate(LocalDate.now());
        }
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        if (account.getStatus() == null) {
            account.setStatus(AccountStatus.ACTIVE); // trạng thái mặc định
        }
        return accountRepository.save(account);
    }

    public Account update(Long id, Account updated) {
        Account acc = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (updated.getAccountNumber() != null) {
            acc.setAccountNumber(updated.getAccountNumber());
        }

        if (updated.getBalance() != null) {
            acc.setBalance(updated.getBalance());
        }

        if (updated.getTransactionLimit() != null) {
            acc.setTransactionLimit(updated.getTransactionLimit());
        }

        if (updated.getCustomer() != null && updated.getCustomer().getId() != null) {
            acc.setCustomer(updated.getCustomer());
        }

        return accountRepository.save(acc);
    }

    public Account updateStatus(Long accountId, AccountStatus newStatus) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        AccountStatus oldStatus = account.getStatus();

        account.setStatus(newStatus);
        accountRepository.save(account);

        AccountStatusHistory history = AccountStatusHistory.builder()
                .account(account)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedAt(LocalDateTime.now())
                .build();

        historyRepository.save(history);

        return account;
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
