package com.example.banking_api.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.banking_api.entity.Account;
import com.example.banking_api.entity.Transaction;
import com.example.banking_api.repository.AccountRepository;
import com.example.banking_api.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    // ví dụ: phí = 1% số tiền
    private BigDecimal calculateFee(BigDecimal amount) {
        return amount.multiply(new BigDecimal("0.01"));
    }

    @Transactional
    public Transaction withdraw(Long accountId, BigDecimal amount, String location) {
        Account acc = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // kiểm tra hạn mức
        if (acc.getTransactionLimit() != null &&
                amount.compareTo(acc.getTransactionLimit()) > 0) {
            throw new RuntimeException("Vượt hạn mức giao dịch");
        }

        BigDecimal fee = calculateFee(amount);
        BigDecimal total = amount.add(fee);

        if (acc.getBalance().compareTo(total) < 0) {
            throw new RuntimeException("Số dư không đủ");
        }

        acc.setBalance(acc.getBalance().subtract(total));
        accountRepository.save(acc);

        Transaction tx = Transaction.builder()
                .fromAccount(acc)
                .amount(amount)
                .fee(fee)
                .location(location)
                .createdAt(LocalDateTime.now())
                .type("WITHDRAW")
                .build();

        return transactionRepository.save(tx);
    }

    @Transactional
    public Transaction transfer(Long fromId, Long toId, BigDecimal amount, String location) {
        Account from = accountRepository.findById(fromId)
                .orElseThrow(() -> new RuntimeException("Source account not found"));
        Account to = accountRepository.findById(toId)
                .orElseThrow(() -> new RuntimeException("Target account not found"));

        if (from.getTransactionLimit() != null &&
                amount.compareTo(from.getTransactionLimit()) > 0) {
            throw new RuntimeException("Vượt hạn mức giao dịch");
        }

        BigDecimal fee = calculateFee(amount);
        BigDecimal total = amount.add(fee);

        if (from.getBalance().compareTo(total) < 0) {
            throw new RuntimeException("Số dư không đủ");
        }

        from.setBalance(from.getBalance().subtract(total));
        to.setBalance(to.getBalance().add(amount));

        accountRepository.save(from);
        accountRepository.save(to);

        Transaction tx = Transaction.builder()
                .fromAccount(from)
                .toAccount(to)
                .amount(amount)
                .fee(fee)
                .location(location)
                .createdAt(LocalDateTime.now())
                .type("TRANSFER")
                .build();

        return transactionRepository.save(tx);
    }
}
