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
}