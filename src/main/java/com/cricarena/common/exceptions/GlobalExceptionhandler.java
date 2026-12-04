package com.cricarena.common.exceptions;

public class GlobalExceptionhandler extends RuntimeException {
    public GlobalExceptionhandler(String message) {
        super(message);
    }
}
