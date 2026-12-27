package com.rahul.payflow.exception;

import org.springframework.http.HttpStatus;

public class WalletNotFoundException extends PayFlowException {

    public WalletNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "WALLET_NOT_FOUND", message);
    }
}