package com.rahul.payflow.exception;

import lombok.Getter;

@Getter
public abstract class PayFlowException extends RuntimeException {

    private final String code;

    protected PayFlowException(String code, String message) {
        super(message);
        this.code = code;
    }
}