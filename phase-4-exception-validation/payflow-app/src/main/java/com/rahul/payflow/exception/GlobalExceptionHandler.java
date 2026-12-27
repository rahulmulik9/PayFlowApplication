package com.rahul.payflow.exception;

import com.rahul.payflow.dto.ErrorResponse;
import com.rahul.payflow.dto.FieldErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Our own exceptions: each one brings its own status and code
    @ExceptionHandler(PayFlowException.class)
    public ResponseEntity<ErrorResponse> handlePayFlowError(PayFlowException ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.getStatus())
                .body(ErrorResponse.of(ex.getCode(), ex.getMessage(), request.getRequestURI()));
    }

    // 2. @Valid failed: show every wrong field with its message
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT) // 422
    public ErrorResponse handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<FieldErrorResponse> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorResponse(error.getField(), error.getDefaultMessage()))
                .toList();
        return ErrorResponse.of("VALIDATION_FAILED", "Some fields are not correct", request.getRequestURI(), fieldErrors);
    }

    // 3. Small rules without their own exception: it does not exist
    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND) // 404
    public ErrorResponse handleNotFound(EntityNotFoundException ex, HttpServletRequest request) {
        return ErrorResponse.of("REQUEST_REFUSED", ex.getMessage(), request.getRequestURI());
    }

    // 4. Small rules: the current state does not allow it (for example, payee already saved)
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT) // 409
    public ErrorResponse handleWrongState(IllegalStateException ex, HttpServletRequest request) {
        return ErrorResponse.of("REQUEST_REFUSED", ex.getMessage(), request.getRequestURI());
    }

    // 5. Small rules: a value is wrong (for example, sending to yourself)
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT) // 422
    public ErrorResponse handleWrongValue(IllegalArgumentException ex, HttpServletRequest request) {
        return ErrorResponse.of("REQUEST_REFUSED", ex.getMessage(), request.getRequestURI());
    }

    // 6. @Version found that another request changed the wallet first
    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT) // 409
    public ErrorResponse handleConflict(OptimisticLockingFailureException ex, HttpServletRequest request) {
        return ErrorResponse.of("WALLET_CHANGED", "Wallet was just changed. Please try again.", request.getRequestURI());
    }
}