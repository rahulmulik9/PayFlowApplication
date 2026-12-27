package com.rahul.payflow.exception;

import org.springframework.http.HttpStatus;

public class InsufficientBalanceException extends PayFlowException {

    public InsufficientBalanceException() {
        super(HttpStatus.CONFLICT, "INSUFFICIENT_BALANCE", "Insufficient balance");
    }
}