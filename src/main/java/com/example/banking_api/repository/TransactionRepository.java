package com.example.banking_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.banking_api.entity.Account;
import com.example.banking_api.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    long countByFromAccount(Account account);
}