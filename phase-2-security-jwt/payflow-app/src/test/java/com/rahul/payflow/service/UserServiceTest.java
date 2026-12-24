package com.rahul.payflow.service;

import com.rahul.payflow.dto.RegisterRequest;
import com.rahul.payflow.dto.RegisterResponse;
import com.rahul.payflow.dto.UpdateUserRequest;
import com.rahul.payflow.dto.UserResponse;
import com.rahul.payflow.entity.User;
import com.rahul.payflow.entity.Wallet;
import com.rahul.payflow.repository.UserRepository;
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
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private UserService userService;

    // ---------- register ----------

    @Test
    void register_whenEmailIsNew_createsUserAndWallet() {
        RegisterRequest request = new RegisterRequest("Priya", "priya@gmail.com", "test1234");
        when(userRepository.existsByEmail("priya@gmail.com")).thenReturn(false);
        when(userRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        when(walletRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        RegisterResponse response = userService.register(request);

        assertEquals("priya@gmail.com", response.user().email());
        assertEquals(BigDecimal.ZERO, response.wallet().balance());
        assertEquals("INR", response.wallet().currency());
        verify(userRepository, times(1)).save(any());
        verify(walletRepository, times(1)).save(any());
    }

    @Test
    void register_whenEmailAlreadyExists_isRefused() {
        RegisterRequest request = new RegisterRequest("Rahul", "rahul@gmail.com", "test1234");
        when(userRepository.existsByEmail("rahul@gmail.com")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> userService.register(request));

        verify(userRepository, never()).save(any());
        verify(walletRepository, never()).save(any());
    }

    @Test
    void register_whenSameEmailInCapitalsWithSpaces_isRefused() {
        RegisterRequest request = new RegisterRequest("Rahul", " RAHUL@Gmail.com ", "test1234");
        when(userRepository.existsByEmail("rahul@gmail.com")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> userService.register(request));

        verify(userRepository, never()).save(any());
        verify(walletRepository, never()).save(any());
    }

    // ---------- getUser ----------

    @Test
    void getUser_whenUserExists_returnsUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(rahul()));

        UserResponse response = userService.getUser(1L);

        assertEquals("Rahul", response.fullName());
        assertEquals("rahul@gmail.com", response.email());
    }

    @Test
    void getUser_whenUserDoesNotExist_isRefused() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.getUser(99L));
    }

    // ---------- updateUser ----------

    @Test
    void updateUser_whenEmailIsFree_changesNameAndEmail() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(rahul()));
        when(userRepository.existsByEmail("rahul.kumar@gmail.com")).thenReturn(false);

        UserResponse response = userService.updateUser(1L,
                new UpdateUserRequest("Rahul Kumar", "rahul.kumar@gmail.com"));

        assertEquals("Rahul Kumar", response.fullName());
        assertEquals("rahul.kumar@gmail.com", response.email());
    }

    @Test
    void updateUser_whenEmailBelongsToSomeoneElse_isRefused() {
        User rahul = rahul();
        when(userRepository.findById(1L)).thenReturn(Optional.of(rahul));
        when(userRepository.existsByEmail("priya@gmail.com")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> userService.updateUser(1L,
                new UpdateUserRequest("Rahul", "priya@gmail.com")));

        assertEquals("rahul@gmail.com", rahul.getEmail()); // not changed
    }

    // ---------- deactivateUser ----------

    @Test
    void deactivateUser_whenBalanceIsZero_closesAccount() {
        User rahul = rahul();
        when(userRepository.findById(1L)).thenReturn(Optional.of(rahul));
        when(walletRepository.findByUserId(1L)).thenReturn(Optional.of(walletOf(rahul, "0")));

        userService.deactivateUser(1L);

        assertFalse(rahul.isActive());
    }

    @Test
    void deactivateUser_whenWalletHasMoney_isRefused() {
        User rahul = rahul();
        when(userRepository.findById(1L)).thenReturn(Optional.of(rahul));
        when(walletRepository.findByUserId(1L)).thenReturn(Optional.of(walletOf(rahul, "100")));

        assertThrows(IllegalStateException.class, () -> userService.deactivateUser(1L));

        assertTrue(rahul.isActive()); // still open
    }

    // ---------- test data ----------

    private User rahul() {
        return User.builder()
                .id(1L).fullName("Rahul").email("rahul@gmail.com").active(true)
                .build();
    }

    private Wallet walletOf(User user, String balance) {
        return Wallet.builder()
                .id(10L).user(user).balance(new BigDecimal(balance)).currency("INR")
                .build();
    }
}