package com.rahul.payflow.dto;

public record RegisterResponse(
        UserResponse user,
        WalletResponse wallet
) {
}