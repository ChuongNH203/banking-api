package com.example.banking_api.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.banking_api.entity.Account;
import com.example.banking_api.entity.RecurringTransaction;
import com.example.banking_api.entity.Transaction;
import com.example.banking_api.repository.AccountRepository;
import com.example.banking_api.repository.RecurringTransactionRepository;
import com.example.banking_api.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RecurringTransactionService {

    private final RecurringTransactionRepository recurringRepo;
    private final AccountRepository accountRepo;
    private final TransactionRepository txRepo;

    @Scheduled(cron = "0 */1 * * * *") // chạy mỗi 1 phút
    public void processRecurringTransactions() {

        List<RecurringTransaction> list =
                recurringRepo.findByNextRunBefore(LocalDateTime.now());

        for (RecurringTransaction r : list) {

            Account acc = r.getAccount();

            if (r.getType().equals("DEPOSIT")) {
                acc.setBalance(acc.getBalance().add(r.getAmount()));
            } else if (r.getType().equals("PAYMENT")) {
                acc.setBalance(acc.getBalance().subtract(r.getAmount()));
            }

            accountRepo.save(acc);

            Transaction tx = Transaction.builder()
                    .fromAccount(null)
                    .toAccount(acc)
                    .amount(r.getAmount())
                    .fee(null)
                    .location("SYSTEM")
                    .type("RECURRING_" + r.getType())
                    .createdAt(LocalDateTime.now())
                    .build();

            txRepo.save(tx);

            // cập nhật lần chạy tiếp theo
            switch (r.getSchedule()) {
                case "MONTHLY" -> r.setNextRun(r.getNextRun().plus(1, ChronoUnit.MONTHS));
                case "WEEKLY" -> r.setNextRun(r.getNextRun().plus(1, ChronoUnit.WEEKS));
                default -> r.setNextRun(r.getNextRun().plus(1, ChronoUnit.DAYS));
            }

            recurringRepo.save(r);
        }
    }
}
