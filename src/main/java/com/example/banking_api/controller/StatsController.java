package com.example.banking_api.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.banking_api.repository.AccountRepository;
import com.example.banking_api.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @GetMapping("/accounts-by-balance")
    public Map<String, Long> accountsByBalance() {
        var accounts = accountRepository.findAll();

        long high = accounts.stream()
                .filter(a -> a.getBalance().compareTo(new BigDecimal("100000000")) >= 0)
                .count();

        long medium = accounts.stream()
                .filter(a -> a.getBalance().compareTo(new BigDecimal("10000000")) >= 0
                        && a.getBalance().compareTo(new BigDecimal("100000000")) < 0)
                .count();

        long low = accounts.size() - high - medium;

        return Map.of(
                "HIGH", high,
                "MEDIUM", medium,
                "LOW", low
        );
    }

    @GetMapping("/transaction-count")
    public long transactionCount() {
        return transactionRepository.count();
    }
}
