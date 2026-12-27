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
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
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

    // 7. We cannot even read the value: a wrong date, or "abc" as an amount
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 400
    public ErrorResponse handleUnreadable(RuntimeException ex, HttpServletRequest request) {
        return ErrorResponse.of("BAD_REQUEST", "We could not read a value in your request", request.getRequestURI());
    }

    // 8. Login failed, or the refresh token is not valid
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED) // 401
    public ErrorResponse handleLoginFailed(AuthenticationException ex, HttpServletRequest request) {
        return ErrorResponse.of("UNAUTHORIZED", "Login failed. Check your details and try again.", request.getRequestURI());
    }

    // 9. OwnershipChecker refused: this belongs to another person
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN) // 403
    public ErrorResponse handleNotAllowed(AccessDeniedException ex, HttpServletRequest request) {
        return ErrorResponse.of("FORBIDDEN", "You are not allowed to do this", request.getRequestURI());
    }

    // 10. Everything we did not expect: full details in our log, a simple message for the user
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // 500
    public ErrorResponse handleUnexpected(RuntimeException ex, HttpServletRequest request) {
        log.error("Unexpected error at {}", request.getRequestURI(), ex);
        return ErrorResponse.of("INTERNAL_ERROR", "Something went wrong. Please try again.", request.getRequestURI());
    }
}