package com.rahul.payflow.exception;

public class InsufficientBalanceException extends PayFlowException {

    public InsufficientBalanceException() {
        super("INSUFFICIENT_BALANCE", "Insufficient balance");
    }
}