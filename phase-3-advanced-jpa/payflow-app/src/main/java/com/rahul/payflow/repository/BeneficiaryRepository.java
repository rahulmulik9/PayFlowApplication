package com.rahul.payflow.repository;

import com.rahul.payflow.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    List<Beneficiary> findByUserId(Long userId);

    boolean existsByUserIdAndWalletId(Long userId, Long walletId);
}