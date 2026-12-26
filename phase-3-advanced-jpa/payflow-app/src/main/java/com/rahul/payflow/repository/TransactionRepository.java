package com.rahul.payflow.repository;

import com.rahul.payflow.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import java.time.Instant;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

//    // Bring the wallets and their users in the same query (fixes N+1)
//    @EntityGraph(attributePaths = {"fromWallet.user", "toWallet.user"})
//    @Query("""
//            select t from Transaction t
//            where t.fromWallet.id = :walletId or t.toWallet.id = :walletId
//            """)
//    Page<Transaction> findHistory(@Param("walletId") Long walletId, Pageable pageable);

    // Bring the wallets and their users in the same query (fixes N+1)
    @EntityGraph(attributePaths = {"fromWallet.user", "toWallet.user"})
    @Query("""
            select t from Transaction t
            where (t.fromWallet.id = :walletId or t.toWallet.id = :walletId)
              and t.createdAt >= :start and t.createdAt < :end
            """)
    Page<Transaction> findHistory(@Param("walletId") Long walletId,
                                  @Param("start") Instant start,
                                  @Param("end") Instant end,
                                  Pageable pageable);
}