package com.rahul.payflow.service;

import com.rahul.payflow.dto.TransactionResponse;
import com.rahul.payflow.dto.WalletResponse;
import com.rahul.payflow.entity.Transaction;
import com.rahul.payflow.entity.TransactionStatus;
import com.rahul.payflow.entity.TransactionType;
import com.rahul.payflow.entity.Wallet;
import com.rahul.payflow.exception.AccountClosedException;
import com.rahul.payflow.exception.InsufficientBalanceException;
import com.rahul.payflow.exception.RequestRefusedException;
import com.rahul.payflow.exception.WalletNotFoundException;
import com.rahul.payflow.repository.TransactionRepository;
import com.rahul.payflow.repository.WalletRepository;
import com.rahul.payflow.security.OwnershipChecker;
import com.rahul.payflow.entity.EntryType;
import com.rahul.payflow.entity.LedgerEntry;
import com.rahul.payflow.repository.LedgerEntryRepository;
import com.rahul.payflow.dto.BalanceCheckResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletService {

    // A "day" for our users is a day in India
    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final OwnershipChecker ownershipChecker;
    private final LedgerEntryRepository ledgerEntryRepository;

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

        Transaction transaction = transactionRepository.save(Transaction.builder()
                .toWallet(wallet)
                .type(TransactionType.DEPOSIT)
                .amount(amount)
                .status(TransactionStatus.SUCCESS)
                .build());

        ledgerEntryRepository.save(LedgerEntry.builder()
                .transaction(transaction)
                .wallet(wallet)
                .type(EntryType.CREDIT) // money in
                .amount(amount)
                .build());

        return WalletResponse.from(wallet);
    }

    @Transactional
    public WalletResponse withdraw(Long walletId, BigDecimal amount) {
        checkAmount(amount);
        Wallet wallet = findActiveWallet(walletId);
        ownershipChecker.checkOwner(wallet);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException();
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));

        Transaction transaction = transactionRepository.save(Transaction.builder()
                .fromWallet(wallet)
                .type(TransactionType.WITHDRAWAL)
                .amount(amount)
                .status(TransactionStatus.SUCCESS)
                .build());

        ledgerEntryRepository.save(LedgerEntry.builder()
                .transaction(transaction)
                .wallet(wallet)
                .type(EntryType.DEBIT) // money out
                .amount(amount)
                .build());

        return WalletResponse.from(wallet);
    }

    // from and to are optional. No dates = the full history
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getHistory(Long walletId, LocalDate from, LocalDate to, Pageable pageable) {
        Wallet wallet = findWallet(walletId); // unknown wallet gives "not found", not an empty page
        ownershipChecker.checkOwnerOrAdmin(wallet.getUser());

        Instant start = from == null ? Instant.EPOCH : from.atStartOfDay(INDIA).toInstant();
        Instant end = to == null ? Instant.now().plus(1, ChronoUnit.DAYS)
                : to.plusDays(1).atStartOfDay(INDIA).toInstant(); // the "to" day is included

        if (!start.isBefore(end)) {
            throw new RequestRefusedException(HttpStatus.UNPROCESSABLE_CONTENT, "'from' must not be after 'to'");
        }
        return transactionRepository.findHistory(walletId, start, end, pageable).map(TransactionResponse::from);
    }

    private Wallet findWallet(Long walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found: " + walletId));
    }

    private Wallet findActiveWallet(Long walletId) {
        Wallet wallet = findWallet(walletId);
        if (!wallet.getUser().isActive()) {
            throw new AccountClosedException();
        }
        return wallet;
    }

    private void checkAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new RequestRefusedException(HttpStatus.UNPROCESSABLE_CONTENT, "Amount must be greater than zero");
        }
    }
    // Balance from the ledger = all CREDIT - all DEBIT
    @Transactional(readOnly = true)
    public BalanceCheckResponse checkBalance(Long walletId) {
        Wallet wallet = findWallet(walletId);

        BigDecimal credits = ledgerEntryRepository.sumAmount(walletId, EntryType.CREDIT);
        BigDecimal debits = ledgerEntryRepository.sumAmount(walletId, EntryType.DEBIT);
        BigDecimal ledgerBalance = credits.subtract(debits);

        boolean matches = wallet.getBalance().compareTo(ledgerBalance) == 0;
        return new BalanceCheckResponse(walletId, wallet.getBalance(), ledgerBalance, matches);
    }
}