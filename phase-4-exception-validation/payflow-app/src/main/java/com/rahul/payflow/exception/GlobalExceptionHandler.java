package com.rahul.payflow.exception;

import com.rahul.payflow.dto.ErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
@ResponseStatus(HttpStatus.BAD_REQUEST) // every error is 400 for now, proper codes come in Step 3
public class GlobalExceptionHandler {

    // 1. @Valid failed: put every wrong field in one message (a proper list comes in Step 4)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ErrorResponse handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ErrorResponse.of("VALIDATION_FAILED", message, request.getRequestURI());
    }

    // 2. A rule in our services refused the request (exact codes come in Step 2)
    @ExceptionHandler({EntityNotFoundException.class, IllegalStateException.class, IllegalArgumentException.class})
    public ErrorResponse handleBusinessError(RuntimeException ex, HttpServletRequest request) {
        return ErrorResponse.of("REQUEST_REFUSED", ex.getMessage(), request.getRequestURI());
    }

    // 3. @Version found that another request changed the wallet first
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ErrorResponse handleConflict(OptimisticLockingFailureException ex, HttpServletRequest request) {
        return ErrorResponse.of("WALLET_CHANGED", "Wallet was just changed. Please try again.", request.getRequestURI());
    }
    // Our own exceptions: each one brings its own code
    @ExceptionHandler(PayFlowException.class)
    public ErrorResponse handlePayFlowError(PayFlowException ex, HttpServletRequest request) {
        return ErrorResponse.of(ex.getCode(), ex.getMessage(), request.getRequestURI());
    }
}