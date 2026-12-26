package com.rahul.payflow.service;

import com.rahul.payflow.dto.TransactionResponse;
import com.rahul.payflow.dto.WalletResponse;
import com.rahul.payflow.entity.Transaction;
import com.rahul.payflow.entity.TransactionStatus;
import com.rahul.payflow.entity.TransactionType;
import com.rahul.payflow.entity.Wallet;
import com.rahul.payflow.repository.TransactionRepository;
import com.rahul.payflow.repository.WalletRepository;
import com.rahul.payflow.security.OwnershipChecker;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final OwnershipChecker ownershipChecker;

    @Transactional(readOnly = true)
    public WalletResponse getWallet(Long walletId) {
        Wallet wallet = findWallet(walletId);
        ownershipChecker.checkOwnerOrAdmin(wallet.getUser());
        return WalletResponse.from(wallet);
    }

    @Transactional
    public WalletResponse deposit(Long walletId, BigDecimal amount) {
        checkAmount(amount);
        Wallet wallet = findActiveWallet(walletId);
        ownershipChecker.checkOwner(wallet);
        wallet.setBalance(wallet.getBalance().add(amount));

        transactionRepository.save(Transaction.builder()
                .toWallet(wallet)
                .type(TransactionType.DEPOSIT)
                .amount(amount)
                .status(TransactionStatus.SUCCESS)
                .build());

        return WalletResponse.from(wallet);
    }

    @Transactional
    public WalletResponse withdraw(Long walletId, BigDecimal amount) {
        checkAmount(amount);
        Wallet wallet = findActiveWallet(walletId);
        ownershipChecker.checkOwner(wallet);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance");
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));

        transactionRepository.save(Transaction.builder()
                .fromWallet(wallet)
                .type(TransactionType.WITHDRAWAL)
                .amount(amount)
                .status(TransactionStatus.SUCCESS)
                .build());

        return WalletResponse.from(wallet);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getHistory(Long walletId, Pageable pageable) {
        Wallet wallet = findWallet(walletId); // unknown wallet gives "not found", not an empty page
        ownershipChecker.checkOwnerOrAdmin(wallet.getUser());
        return transactionRepository.findHistory(walletId, pageable).map(TransactionResponse::from);
    }

    private Wallet findWallet(Long walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new EntityNotFoundException("Wallet not found: " + walletId));
    }

    private Wallet findActiveWallet(Long walletId) {
        Wallet wallet = findWallet(walletId);
        if (!wallet.getUser().isActive()) {
            throw new IllegalStateException("Account is closed");
        }
        return wallet;
    }

    private void checkAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }
}