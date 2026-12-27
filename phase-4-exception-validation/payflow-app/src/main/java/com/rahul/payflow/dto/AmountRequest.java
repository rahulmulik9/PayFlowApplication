package com.rahul.payflow.dto;

import com.rahul.payflow.validation.PositiveAmount;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AmountRequest(
        @NotNull(message = "Amount is required")
        @PositiveAmount
        @DecimalMax(value = "999999999999999", message = "Amount is too large")
        BigDecimal amount
) {
}