package com.prashant.bankflow.service;

import com.prashant.bankflow.model.Account;
import com.prashant.bankflow.model.LedgerEntry;
import com.prashant.bankflow.repository.AccountRepository;
import com.prashant.bankflow.repository.LedgerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class BankingService {
    private final AccountRepository accounts;
    private final LedgerRepository ledger;

    public BankingService(AccountRepository accounts, LedgerRepository ledger) {
        this.accounts = accounts;
        this.ledger = ledger;
    }

    private BigDecimal validateAmount(BigDecimal raw) {
        if (raw == null || raw.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        try {
            return raw.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Amount can have at most two decimal places.");
        }
    }

    @Transactional
    public Account createAccount(String owner) {
        if (owner == null || owner.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name is required.");
        }
        String clean = owner.trim();
        if (clean.length() > 80) {
            throw new IllegalArgumentException("Account holder name is too long.");
        }
        return accounts.save(new Account(clean));
    }

    @Transactional(readOnly = true)
    public List<Account> listAccounts() {
        return accounts.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional(readOnly = true)
    public Account getAccount(Long id) {
        return accounts.findById(id).orElseThrow(
            () -> new IllegalArgumentException("Account not found: " + id));
    }

    @Transactional
    public Account deposit(Long id, BigDecimal amount) {
        BigDecimal value = validateAmount(amount);
        Account account = getAccount(id);
        account.credit(value);
        ledger.save(new LedgerEntry(account.getId(), null, "DEPOSIT", value));
        return account;
    }

    @Transactional
    public Account withdraw(Long id, BigDecimal amount) {
        BigDecimal value = validateAmount(amount);
        Account account = getAccount(id);
        account.debit(value);
        ledger.save(new LedgerEntry(account.getId(), null, "WITHDRAWAL", value));
        return account;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        if (fromId == null || toId == null || fromId.equals(toId)) {
            throw new IllegalArgumentException("Choose two different accounts.");
        }
        BigDecimal value = validateAmount(amount);
        Account from = getAccount(fromId);
        Account to = getAccount(toId);
        from.debit(value);
        to.credit(value);
        ledger.save(new LedgerEntry(fromId, toId, "TRANSFER_OUT", value));
        ledger.save(new LedgerEntry(toId, fromId, "TRANSFER_IN", value));
    }

    @Transactional(readOnly = true)
    public List<LedgerEntry> recentTransactions() {
        return ledger.findTop12ByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<LedgerEntry> transactionsFor(Long accountId) {
        getAccount(accountId);
        return ledger.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    @Transactional(readOnly = true)
    public long transactionCount() {
        return ledger.count();
    }

    @Transactional(readOnly = true)
    public BigDecimal totalBalance() {
        return accounts.findAll().stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }
}
