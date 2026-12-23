package com.rahul.payflow.service;

import com.rahul.payflow.dto.RegisterRequest;
import com.rahul.payflow.repository.UserRepository;
import com.rahul.payflow.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.rahul.payflow.dto.RegisterResponse;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void register_whenEmailAlreadyExists_isRefused() {
        // Given: this email is already taken
        RegisterRequest request = new RegisterRequest("Rahul", "rahul@gmail.com", "test1234");
        when(userRepository.existsByEmail("rahul@gmail.com")).thenReturn(true);

        // When + Then: register is refused
        assertThrows(IllegalStateException.class, () -> userService.register(request));

        // Then: nothing was saved
        verify(userRepository, never()).save(any());
        verify(walletRepository, never()).save(any());
    }

    @Test
    void register_whenEmailIsNew_createsUserAndWallet() {
        // Given: this email is not registered
        RegisterRequest request = new RegisterRequest("Priya", "priya@gmail.com", "test1234");
        when(userRepository.existsByEmail("priya@gmail.com")).thenReturn(false);
        when(userRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        when(walletRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        // When: she registers
        RegisterResponse response = userService.register(request);

        // Then: the details are correct
        assertEquals("priya@gmail.com", response.user().email());
        assertEquals(BigDecimal.ZERO, response.wallet().balance());
        assertEquals("INR", response.wallet().currency());

        // Then: one user and one wallet were saved
        verify(userRepository, times(1)).save(any());
        verify(walletRepository, times(1)).save(any());
    }
}