package com.rahul.payflow.repository;

import com.rahul.payflow.entity.EntryType;
import com.rahul.payflow.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

    // Total of all CREDIT (or all DEBIT) lines of one wallet. No lines = 0
    @Query("""
            select coalesce(sum(e.amount), 0) from LedgerEntry e
            where e.wallet.id = :walletId and e.type = :type
            """)
    BigDecimal sumAmount(@Param("walletId") Long walletId, @Param("type") EntryType type);
}