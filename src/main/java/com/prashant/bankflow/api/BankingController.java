package com.prashant.bankflow.api;

import com.prashant.bankflow.model.Account;
import com.prashant.bankflow.model.LedgerEntry;
import com.prashant.bankflow.service.BankingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BankingController {
    private final BankingService bank;

    public BankingController(BankingService bank) {
        this.bank = bank;
    }

    public record CreateAccountRequest(@NotBlank String owner) { }
    public record AmountRequest(@NotNull @DecimalMin("0.01") BigDecimal amount) { }
    public record TransferRequest(
        @NotNull Long fromAccountId,
        @NotNull Long toAccountId,
        @NotNull @DecimalMin("0.01") BigDecimal amount) { }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "app", "BankFlow");
    }

    @GetMapping("/accounts")
    public List<Account> accounts() {
        return bank.listAccounts();
    }

    @PostMapping("/accounts")
    public ResponseEntity<Account> create(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bank.createAccount(request.owner()));
    }

    @PostMapping("/accounts/{id}/deposit")
    public Account deposit(@PathVariable Long id, @Valid @RequestBody AmountRequest request) {
        return bank.deposit(id, request.amount());
    }

    @PostMapping("/accounts/{id}/withdraw")
    public Account withdraw(@PathVariable Long id, @Valid @RequestBody AmountRequest request) {
        return bank.withdraw(id, request.amount());
    }

    @PostMapping("/transfers")
    public ResponseEntity<Void> transfer(@Valid @RequestBody TransferRequest request) {
        bank.transfer(request.fromAccountId(), request.toAccountId(), request.amount());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/accounts/{id}/transactions")
    public List<LedgerEntry> accountHistory(@PathVariable Long id) {
        return bank.transactionsFor(id);
    }

    @GetMapping("/transactions")
    public List<LedgerEntry> recent() {
        return bank.recentTransactions();
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return Map.of(
            "accounts", bank.listAccounts().size(),
            "totalBalance", bank.totalBalance(),
            "ledgerEntries", bank.transactionCount()
        );
    }
}
