package com.rahul.payflow.config;

import com.rahul.payflow.entity.Role;
import com.rahul.payflow.entity.User;
import com.rahul.payflow.entity.Wallet;
import com.rahul.payflow.repository.UserRepository;
import com.rahul.payflow.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        createUser("Rahul", "rahul@payflow.com", Role.CUSTOMER);
        createUser("Priya", "priya@payflow.com", Role.CUSTOMER);
        createUser("Admin", "admin@payflow.com", Role.ADMIN);
    }

    private void createUser(String name, String email, Role role) {
        if (userRepository.findByEmail(email).isPresent()) {
            return; // already created on an earlier start
        }

        User user = userRepository.save(User.builder()
                .fullName(name)
                .email(email)
                .password(passwordEncoder.encode("Password@123"))
                .role(role)
                .active(true)
                .build());

        walletRepository.save(Wallet.builder()
                .user(user)
                .balance(BigDecimal.ZERO)
                .currency("INR")
                .build());
    }
}