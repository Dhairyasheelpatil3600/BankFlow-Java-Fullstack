package com.prashant.bankflow.repository;

import com.prashant.bankflow.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
