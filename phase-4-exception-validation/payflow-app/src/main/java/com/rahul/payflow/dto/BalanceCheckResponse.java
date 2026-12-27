package com.rahul.payflow.dto;

import java.math.BigDecimal;

public record BalanceCheckResponse(
        Long walletId,
        BigDecimal savedBalance,
        BigDecimal ledgerBalance,
        boolean matches
) {
}