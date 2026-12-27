package com.rahul.payflow.exception;

import org.springframework.http.HttpStatus;

// For small rules that do not need an exception of their own
public class RequestRefusedException extends PayFlowException {

    public RequestRefusedException(HttpStatus status, String message) {
        super(status, "REQUEST_REFUSED", message);
    }
}