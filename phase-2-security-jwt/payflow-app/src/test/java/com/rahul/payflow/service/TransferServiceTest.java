package com.rahul.payflow.service;

import com.rahul.payflow.dto.TransactionResponse;
import com.rahul.payflow.dto.TransferRequest;
import com.rahul.payflow.entity.TransactionStatus;
import com.rahul.payflow.entity.User;
import com.rahul.payflow.entity.Wallet;
import com.rahul.payflow.repository.TransactionRepository;
import com.rahul.payflow.repository.UserRepository;
import com.rahul.payflow.repository.WalletRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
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
class TransferServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransferService transferService;

    private User rahul;
    private User priya;
    private Wallet rahulWallet;
    private Wallet priyaWallet;

    // Runs before every test: Rahul has 1000, Priya has 200
    @BeforeEach
    void setUp() {
        rahul = User.builder().id(1L).email("rahul@gmail.com").active(true).build();
        priya = User.builder().id(2L).email("priya@gmail.com").active(true).build();
        rahulWallet = Wallet.builder().id(10L).user(rahul).balance(new BigDecimal("1000")).build();
        priyaWallet = Wallet.builder().id(20L).user(priya).balance(new BigDecimal("200")).build();
    }

    @Test
    void transfer_movesMoneyAndKeepsTotalSame() {
        rahulAndPriyaExist();
        when(transactionRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        TransactionResponse response = transferService.transfer(toPriya("500"));

        assertEquals(TransactionStatus.SUCCESS, response.status());
        assertEquals(new BigDecimal("500"), rahulWallet.getBalance());
        assertEquals(new BigDecimal("700"), priyaWallet.getBalance());
        assertEquals(new BigDecimal("1200"), rahulWallet.getBalance().add(priyaWallet.getBalance()));
        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    void transfer_whenBalanceIsLow_isRefused() {
        rahulAndPriyaExist();

        assertThrows(IllegalStateException.class, () -> transferService.transfer(toPriya("5000")));

        assertNothingChanged();
    }

    @Test
    void transfer_whenReceiverIsClosed_isRefused() {
        rahulAndPriyaExist();
        priya.setActive(false);

        assertThrows(IllegalStateException.class, () -> transferService.transfer(toPriya("500")));

        assertNothingChanged();
    }

    @Test
    void transfer_whenSenderIsClosed_isRefused() {
        rahulAndPriyaExist();
        rahul.setActive(false);

        assertThrows(IllegalStateException.class, () -> transferService.transfer(toPriya("500")));

        assertNothingChanged();
    }

    @Test
    void transfer_toOwnWallet_isRefused() {
        when(walletRepository.findById(10L)).thenReturn(Optional.of(rahulWallet));
        when(userRepository.findByEmail("rahul@gmail.com")).thenReturn(Optional.of(rahul));
        when(walletRepository.findByUserId(1L)).thenReturn(Optional.of(rahulWallet));

        TransferRequest request = new TransferRequest(10L, "rahul@gmail.com", new BigDecimal("500"));
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(request));

        assertNothingChanged();
    }

    @Test
    void transfer_whenReceiverDoesNotExist_isRefused() {
        when(walletRepository.findById(10L)).thenReturn(Optional.of(rahulWallet));
        when(userRepository.findByEmail("nobody@gmail.com")).thenReturn(Optional.empty());

        TransferRequest request = new TransferRequest(10L, "nobody@gmail.com", new BigDecimal("500"));
        assertThrows(EntityNotFoundException.class, () -> transferService.transfer(request));

        assertNothingChanged();
    }

    @Test
    void transfer_whenAmountIsBelowOneRupee_isRefused() {
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(toPriya("0.99")));

        assertNothingChanged();
    }

    @Test
    void transfer_whenAmountIsAboveOneLakh_isRefused() {
        assertThrows(IllegalArgumentException.class, () -> transferService.transfer(toPriya("100001")));

        assertNothingChanged();
    }

    // ---------- helpers ----------

    private void rahulAndPriyaExist() {
        when(walletRepository.findById(10L)).thenReturn(Optional.of(rahulWallet));
        when(userRepository.findByEmail("priya@gmail.com")).thenReturn(Optional.of(priya));
        when(walletRepository.findByUserId(2L)).thenReturn(Optional.of(priyaWallet));
    }

    private TransferRequest toPriya(String amount) {
        return new TransferRequest(10L, "priya@gmail.com", new BigDecimal(amount));
    }

    private void assertNothingChanged() {
        assertEquals(new BigDecimal("1000"), rahulWallet.getBalance());
        assertEquals(new BigDecimal("200"), priyaWallet.getBalance());
        verify(transactionRepository, never()).save(any());
    }
}