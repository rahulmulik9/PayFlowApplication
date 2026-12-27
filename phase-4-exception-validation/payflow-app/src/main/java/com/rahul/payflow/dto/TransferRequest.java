package com.rahul.payflow.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull(message = "Sender wallet is required")
        Long fromWalletId,

        @NotBlank(message = "Receiver email is required")
        @Email(message = "Enter a valid email")
        String toEmail,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "1", message = "Amount must be at least 1")
        @DecimalMax(value = "100000", message = "Amount can be at most 100000")
        @Digits(integer = 6, fraction = 2, message = "Amount is too large or has more than 2 decimals")
        BigDecimal amount
) {}