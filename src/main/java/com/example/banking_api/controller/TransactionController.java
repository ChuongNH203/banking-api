package com.example.banking_api.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.banking_api.entity.RecurringTransaction;
import com.example.banking_api.entity.Transaction;
import com.example.banking_api.repository.AccountRepository;
import com.example.banking_api.repository.RecurringTransactionRepository;
import com.example.banking_api.repository.TransactionRepository;
import com.example.banking_api.service.TransactionService;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;
    private final AccountRepository accountRepository;
    private final RecurringTransactionRepository recurringRepo;

    // === RECURRENT API (đặt lên đầu để tránh conflict) ===
    @PostMapping("/recurring")
    public RecurringTransaction createRecurring(@RequestBody RecurringRequest req) {

        RecurringTransaction rt = RecurringTransaction.builder()
                .account(accountRepository.findById(req.getAccountId())
                        .orElseThrow(() -> new RuntimeException("Account not found")))
                .amount(req.getAmount())
                .type(req.getType())
                .schedule(req.getSchedule())
                .nextRun(LocalDateTime.now().plusMinutes(1))
                .build();

        return recurringRepo.save(rt);
    }

    @GetMapping("/recurring")
    public List<RecurringTransaction> listRecurring() {
        return recurringRepo.findAll();
    }

    // === SEARCH ===
    @GetMapping("/search")
    public Page<Transaction> search(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime toDate,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return transactionService.search(type, minAmount, maxAmount, fromDate, toDate, page, size, sortBy, direction);
    }

    // === CRUD ===
    @GetMapping
    public List<Transaction> getAll() {
        return transactionRepository.findAll();
    }

    @GetMapping("/detail/{id}")
    public Transaction getById(@PathVariable Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }

    @DeleteMapping("/detail/{id}")
    public void delete(@PathVariable Long id) {
        transactionRepository.deleteById(id);
    }

    // === RÚT TIỀN ===
    @PostMapping("/withdraw")
    public Transaction withdraw(@RequestBody WithdrawRequest request) {
        return transactionService.withdraw(
                request.getAccountId(),
                request.getAmount(),
                request.getLocation()
        );
    }

    // === CHUYỂN KHOẢN ===
    @PostMapping("/transfer")
    public Transaction transfer(@RequestBody TransferRequest request) {
        return transactionService.transfer(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount(),
                request.getLocation()
        );
    }

    // === REQUEST DTO ===
    @Getter @Setter
    public static class WithdrawRequest {
        private Long accountId;
        private BigDecimal amount;
        private String location;
    }

    @Getter @Setter
    public static class TransferRequest {
        private Long fromAccountId;
        private Long toAccountId;
        private BigDecimal amount;
        private String location;
    }

    @Getter @Setter
    public static class RecurringRequest {
        private Long accountId;
        private BigDecimal amount;
        private String type;
        private String schedule;
    }
}
