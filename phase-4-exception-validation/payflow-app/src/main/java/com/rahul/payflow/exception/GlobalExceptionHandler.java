package com.rahul.payflow.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@ResponseStatus(HttpStatus.BAD_REQUEST) // every error is 400 for now, proper codes come in Phase 4
public class GlobalExceptionHandler {

    // 1. @Valid failed: return each wrong field with its message
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        return errors;
    }

    // 2. A rule in our services refused the request
    @ExceptionHandler({EntityNotFoundException.class, IllegalStateException.class, IllegalArgumentException.class})
    public Map<String, String> handleBusinessError(RuntimeException ex) {
        return Map.of("message", ex.getMessage());
    }

    // 3. @Version found that another request changed the wallet first
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public Map<String, String> handleConflict(OptimisticLockingFailureException ex) {
        return Map.of("message", "Wallet was just changed. Please try again.");
    }
}