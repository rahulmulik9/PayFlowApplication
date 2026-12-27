package com.rahul.payflow.exception;

public class WalletNotFoundException extends PayFlowException {

    public WalletNotFoundException(String message) {
        super("WALLET_NOT_FOUND", message);
    }
}