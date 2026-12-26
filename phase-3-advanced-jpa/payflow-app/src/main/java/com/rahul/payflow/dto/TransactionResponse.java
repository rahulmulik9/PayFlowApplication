package com.rahul.payflow.dto;

import com.rahul.payflow.entity.Transaction;
import com.rahul.payflow.entity.TransactionStatus;
import com.rahul.payflow.entity.TransactionType;
import com.rahul.payflow.entity.Wallet;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        Long fromWalletId,
        String fromName,
        Long toWalletId,
        String toName,
        TransactionType type,
        BigDecimal amount,
        TransactionStatus status,
        Instant createdAt
) {
    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                walletId(transaction.getFromWallet()),
                name(transaction.getFromWallet()),
                walletId(transaction.getToWallet()),
                name(transaction.getToWallet()),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getStatus(),
                transaction.getCreatedAt());
    }

    // A deposit has no "from wallet", and a withdrawal has no "to wallet"
    private static Long walletId(Wallet wallet) {
        return wallet == null ? null : wallet.getId();
    }

    // This line goes to the database for each new person: the N+1 problem
    private static String name(Wallet wallet) {
        return wallet == null ? null : wallet.getUser().getFullName();
    }
}