package com.rahul.payflow.exception;

import org.springframework.http.HttpStatus;

public class UserNotFoundException extends PayFlowException {

    public UserNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", message);
    }
}