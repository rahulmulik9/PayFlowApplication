package com.rahul.payflow.service;

import com.rahul.payflow.dto.RegisterRequest;
import com.rahul.payflow.dto.RegisterResponse;
import com.rahul.payflow.dto.UpdateUserRequest;
import com.rahul.payflow.dto.UserResponse;
import com.rahul.payflow.dto.WalletResponse;
import com.rahul.payflow.entity.Role;
import com.rahul.payflow.entity.User;
import com.rahul.payflow.entity.Wallet;
import com.rahul.payflow.exception.EmailAlreadyUsedException;
import com.rahul.payflow.exception.RequestRefusedException;
import com.rahul.payflow.exception.UserNotFoundException;
import com.rahul.payflow.exception.WalletNotFoundException;
import com.rahul.payflow.repository.UserRepository;
import com.rahul.payflow.repository.WalletRepository;
import com.rahul.payflow.security.OwnershipChecker;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final OwnershipChecker ownershipChecker;

    // User and wallet are saved together, or not at all
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        User user = userRepository.save(User.builder()
                .fullName(request.fullName())
                .email(email)
                .password(passwordEncoder.encode(request.password())) // saves the hash, never the real password
                .role(Role.CUSTOMER)
                .active(true)
                .build());

        Wallet wallet = walletRepository.save(Wallet.builder()
                .user(user)
                .balance(BigDecimal.ZERO)
                .currency("INR")
                .build());

        return new RegisterResponse(UserResponse.from(user), WalletResponse.from(wallet));
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        User user = findUser(id);
        ownershipChecker.checkOwnerOrAdmin(user);
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::from);
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findUser(id);
        ownershipChecker.checkOwner(user);   // new
        String email = normalizeEmail(request.email());

        if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        user.setFullName(request.fullName());
        user.setEmail(email);
        return UserResponse.from(user); // no save(): Hibernate saves the change at commit
    }

    @Transactional
    public void deactivateUser(Long id) {
        User user = findUser(id);
        ownershipChecker.checkOwnerOrAdmin(user);   // new
        Wallet wallet = walletRepository.findByUserId(id)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found for user " + id));

        if (wallet.getBalance().signum() != 0) {
            throw new RequestRefusedException(HttpStatus.CONFLICT, "Withdraw the balance before closing the account");
        }
        user.setActive(false);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}