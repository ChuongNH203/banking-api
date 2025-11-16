package com.example.banking_api.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.banking_api.entity.Account;
import com.example.banking_api.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
        long countByFromAccount(Account account);

    // Search nâng cao
    @Query("""
        SELECT t FROM Transaction t
        WHERE (:type IS NULL OR t.type = :type)
        AND (:minAmount IS NULL OR t.amount >= :minAmount)
        AND (:maxAmount IS NULL OR t.amount <= :maxAmount)
        AND (:fromDate IS NULL OR t.createdAt >= :fromDate)
        AND (:toDate IS NULL OR t.createdAt <= :toDate)
    """)
    Page<Transaction> searchTransactions(
            @Param("type") String type,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );
}