package com.example.banking_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.banking_api.entity.AccountStatusHistory;

public interface AccountStatusHistoryRepository extends JpaRepository<AccountStatusHistory, Long> {
}
