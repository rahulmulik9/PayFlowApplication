package com.rahul.payflow.service;

import com.rahul.payflow.dto.TransactionResponse;
import com.rahul.payflow.dto.TransferRequest;
import com.rahul.payflow.entity.*;
import com.rahul.payflow.exception.AccountClosedException;
import com.rahul.payflow.exception.InsufficientBalanceException;
import com.rahul.payflow.exception.UserNotFoundException;
import com.rahul.payflow.exception.WalletNotFoundException;
import com.rahul.payflow.repository.LedgerEntryRepository;
import com.rahul.payflow.repository.TransactionRepository;
import com.rahul.payflow.repository.UserRepository;
import com.rahul.payflow.repository.WalletRepository;
import com.rahul.payflow.security.OwnershipChecker;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class TransferService {

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("1");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("100000");

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final OwnershipChecker ownershipChecker;
    private final LedgerEntryRepository ledgerEntryRepository;

    // Debit, credit and the transaction row commit together, or all roll back
    @Transactional
    public TransactionResponse transfer(TransferRequest request) {
        BigDecimal amount = request.amount();
        checkAmount(amount);

        Wallet from = walletRepository.findById(request.fromWalletId())
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found: " + request.fromWalletId()));
        ownershipChecker.checkOwner(from);   // new

        String toEmail = request.toEmail().trim().toLowerCase(Locale.ROOT);
        User receiver = userRepository.findByEmail(toEmail)
                .orElseThrow(() -> new UserNotFoundException("Receiver not found"));
        Wallet to = walletRepository.findByUserId(receiver.getId())
                .orElseThrow(() -> new WalletNotFoundException("Receiver wallet not found"));

        if (from.getId().equals(to.getId())) {
            throw new IllegalArgumentException("Cannot transfer to your own wallet");
        }
        if (!from.getUser().isActive() || !receiver.isActive()) {
            throw new AccountClosedException();
        }
        if (from.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException();
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        Transaction transaction = transactionRepository.save(Transaction.builder()
                .fromWallet(from)
                .toWallet(to)
                .type(TransactionType.TRANSFER)
                .amount(amount)
                .status(TransactionStatus.SUCCESS)
                .build());

        ledgerEntryRepository.save(LedgerEntry.builder()
                .transaction(transaction)
                .wallet(from)
                .type(EntryType.DEBIT) // sender: money out
                .amount(amount)
                .build());

        ledgerEntryRepository.save(LedgerEntry.builder()
                .transaction(transaction)
                .wallet(to)
                .type(EntryType.CREDIT) // receiver: money in
                .amount(amount)
                .build());
        return TransactionResponse.from(transaction);
    }

    private void checkAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(MIN_AMOUNT) < 0 || amount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("Amount must be between 1 and 100000");
        }
    }
}