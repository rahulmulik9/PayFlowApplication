package com.rahul.payflow.repository;

import com.rahul.payflow.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    @EntityGraph(attributePaths = "wallet.user")
    List<Beneficiary> findByUserId(Long userId);

    boolean existsByUserIdAndWalletId(Long userId, Long walletId);
}