package com.rahul.payflow.exception;

import org.springframework.http.HttpStatus;

public class EmailAlreadyUsedException extends PayFlowException {

    public EmailAlreadyUsedException() {
        super(HttpStatus.CONFLICT, "EMAIL_ALREADY_USED", "Email is already registered");
    }
}