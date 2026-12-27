package com.rahul.payflow.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class PayFlowException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    protected PayFlowException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}