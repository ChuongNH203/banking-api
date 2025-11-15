package com.example.banking_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.banking_api.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByBalanceGreaterThanEqual(java.math.BigDecimal balance);
}
