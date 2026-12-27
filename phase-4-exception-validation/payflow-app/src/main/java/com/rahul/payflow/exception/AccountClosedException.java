package com.rahul.payflow.exception;

import org.springframework.http.HttpStatus;

public class AccountClosedException extends PayFlowException {

    public AccountClosedException() {
        super(HttpStatus.CONFLICT, "ACCOUNT_CLOSED", "Account is closed");
    }
}