package com.rahul.payflow.exception;

public class EmailAlreadyUsedException extends PayFlowException {

    public EmailAlreadyUsedException() {
        super("EMAIL_ALREADY_USED", "Email is already registered");
    }
}