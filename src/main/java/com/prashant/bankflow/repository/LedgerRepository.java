package com.prashant.bankflow.repository;

import com.prashant.bankflow.model.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LedgerRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findTop12ByOrderByCreatedAtDesc();
    List<LedgerEntry> findByAccountIdOrderByCreatedAtDesc(Long accountId);
}
