package com.rahul.payflow.repository;

import com.rahul.payflow.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("""
            select t from Transaction t
            where t.fromWallet.id = :walletId or t.toWallet.id = :walletId
            """)
    Page<Transaction> findHistory(@Param("walletId") Long walletId, Pageable pageable);
}