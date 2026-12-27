package com.rahul.payflow.controller;

import com.rahul.payflow.dto.AmountRequest;
import com.rahul.payflow.dto.BalanceCheckResponse;
import com.rahul.payflow.dto.TransactionResponse;
import com.rahul.payflow.dto.WalletResponse;
import com.rahul.payflow.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping("/{id}")
    public WalletResponse getWallet(@PathVariable Long id) {
        return walletService.getWallet(id);
    }

    @PostMapping("/{id}/deposit")
    public WalletResponse deposit(@PathVariable Long id,@Valid @RequestBody AmountRequest request) {
        return walletService.deposit(id, request.amount());
    }

    @PostMapping("/{id}/withdraw")
    public WalletResponse withdraw(@PathVariable Long id,@Valid @RequestBody AmountRequest request) {
        return walletService.withdraw(id, request.amount());
    }

    // Newest first
    @GetMapping("/{id}/transactions")
    public PagedModel<TransactionResponse> getHistory(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(walletService.getHistory(id, from, to, pageable));
    }

    // ADMIN only, see SecurityConfig
    @GetMapping("/{id}/balance-check")
    public BalanceCheckResponse checkBalance(@PathVariable Long id) {
        return walletService.checkBalance(id);
    }
}