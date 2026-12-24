package com.rahul.payflow.service;

import com.rahul.payflow.dto.WalletResponse;
import com.rahul.payflow.entity.User;
import com.rahul.payflow.entity.Wallet;
import com.rahul.payflow.repository.TransactionRepository;
import com.rahul.payflow.repository.WalletRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private WalletService walletService;

    // ---------- getWallet ----------

    @Test
    void getWallet_whenWalletExists_returnsBalance() {
        when(walletRepository.findById(10L)).thenReturn(Optional.of(wallet("1000", true)));

        WalletResponse response = walletService.getWallet(10L);

        assertEquals(new BigDecimal("1000"), response.balance());
    }

    @Test
    void getWallet_whenWalletDoesNotExist_isRefused() {
        when(walletRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> walletService.getWallet(99L));
    }

    // ---------- deposit ----------

    @Test
    void deposit_addsMoneyAndSavesTransaction() {
        when(walletRepository.findById(10L)).thenReturn(Optional.of(wallet("1000", true)));

        WalletResponse response = walletService.deposit(10L, new BigDecimal("500"));

        assertEquals(new BigDecimal("1500"), response.balance());
        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    void deposit_whenAmountIsZero_isRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> walletService.deposit(10L, BigDecimal.ZERO));

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void deposit_whenAccountIsClosed_isRefused() {
        Wallet wallet = wallet("0", false);
        when(walletRepository.findById(10L)).thenReturn(Optional.of(wallet));

        assertThrows(IllegalStateException.class,
                () -> walletService.deposit(10L, new BigDecimal("500")));

        assertEquals(new BigDecimal("0"), wallet.getBalance()); // not changed
        verify(transactionRepository, never()).save(any());
    }

    // ---------- withdraw ----------

    @Test
    void withdraw_takesMoneyAndSavesTransaction() {
        when(walletRepository.findById(10L)).thenReturn(Optional.of(wallet("1000", true)));

        WalletResponse response = walletService.withdraw(10L, new BigDecimal("100"));

        assertEquals(new BigDecimal("900"), response.balance());
        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    void withdraw_whenAmountIsFullBalance_leavesZero() {
        when(walletRepository.findById(10L)).thenReturn(Optional.of(wallet("1000", true)));

        WalletResponse response = walletService.withdraw(10L, new BigDecimal("1000"));

        assertEquals(new BigDecimal("0"), response.balance());
    }

    @Test
    void withdraw_whenBalanceIsLow_isRefused() {
        Wallet wallet = wallet("100", true);
        when(walletRepository.findById(10L)).thenReturn(Optional.of(wallet));

        assertThrows(IllegalStateException.class,
                () -> walletService.withdraw(10L, new BigDecimal("500")));

        assertEquals(new BigDecimal("100"), wallet.getBalance()); // not changed
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void withdraw_whenAmountIsNegative_isRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> walletService.withdraw(10L, new BigDecimal("-100")));

        verify(transactionRepository, never()).save(any());
    }

    // ---------- test data ----------

    private Wallet wallet(String balance, boolean active) {
        User user = User.builder().id(1L).fullName("Rahul").active(active).build();
        return Wallet.builder()
                .id(10L).user(user).balance(new BigDecimal(balance)).currency("INR")
                .build();
    }
}