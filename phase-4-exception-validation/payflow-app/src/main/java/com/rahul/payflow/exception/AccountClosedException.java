package com.rahul.payflow.exception;

public class AccountClosedException extends PayFlowException {

    public AccountClosedException() {
        super("ACCOUNT_CLOSED", "Account is closed");
    }
}