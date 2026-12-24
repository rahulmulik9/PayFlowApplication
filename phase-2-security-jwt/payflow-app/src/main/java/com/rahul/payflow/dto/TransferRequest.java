package com.rahul.payflow.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull Long fromWalletId,
        @NotBlank @Email String toEmail,
        @NotNull @DecimalMin("1") @DecimalMax("100000") @Digits(integer = 6, fraction = 2) BigDecimal amount
) {
}