package com.rahul.payflow.service;

import com.rahul.payflow.dto.LoginRequest;
import com.rahul.payflow.dto.RefreshRequest;
import com.rahul.payflow.dto.TokenResponse;
import com.rahul.payflow.repository.UserRepository;
import com.rahul.payflow.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;

    public TokenResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // wrong email or password: this line throws an error, and the user gets 401
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        Long userId = userRepository.findByEmail(email).orElseThrow().getId();
        return new TokenResponse(
                jwtTokenProvider.createAccessToken(userId),
                jwtTokenProvider.createRefreshToken(userId));
    }

    public TokenResponse refresh(RefreshRequest request) {
        String refreshToken = request.refreshToken();

        if (!jwtTokenProvider.isValid(refreshToken, "REFRESH")) {
            throw new BadCredentialsException("Invalid refresh token");
        }

        Long userId = jwtTokenProvider.getUserId(refreshToken);
        return new TokenResponse(jwtTokenProvider.createAccessToken(userId), refreshToken);
    }
}