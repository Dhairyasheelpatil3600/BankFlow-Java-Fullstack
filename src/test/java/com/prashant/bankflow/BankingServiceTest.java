package com.prashant.bankflow;

import com.prashant.bankflow.model.Account;
import com.prashant.bankflow.service.BankingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class BankingServiceTest {
    @Autowired BankingService bank;

    @Test
    void depositAndWithdrawAdjustBalance() {
        Account account = bank.createAccount("Test User");
        bank.deposit(account.getId(), new BigDecimal("200.00"));
        bank.withdraw(account.getId(), new BigDecimal("45.00"));
        assertThat(bank.getAccount(account.getId()).getBalance())
            .isEqualByComparingTo("155.00");
        assertThat(bank.transactionsFor(account.getId())).hasSize(2);
    }

    @Test
    void transferMovesFundsBetweenAccounts() {
        Account first = bank.createAccount("First");
        Account second = bank.createAccount("Second");
        bank.deposit(first.getId(), new BigDecimal("100.00"));
        bank.transfer(first.getId(), second.getId(), new BigDecimal("35.00"));
        assertThat(bank.getAccount(first.getId()).getBalance())
            .isEqualByComparingTo("65.00");
        assertThat(bank.getAccount(second.getId()).getBalance())
            .isEqualByComparingTo("35.00");
        assertThat(bank.transactionsFor(first.getId())).hasSize(2);
        assertThat(bank.transactionsFor(second.getId())).hasSize(1);
    }

    @Test
    void overdraftIsRejected() {
        Account account = bank.createAccount("No Funds");
        assertThatThrownBy(() -> bank.withdraw(account.getId(), new BigDecimal("1.00")))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Insufficient");
    }

    @Test
    void invalidAmountsAreRejected() {
        Account account = bank.createAccount("Validation");
        assertThatThrownBy(() -> bank.deposit(account.getId(), new BigDecimal("-2")))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> bank.deposit(account.getId(), new BigDecimal("1.234")))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
