package com.rugid.account.exception;

public final class InvalidTokenException extends SecurityException {
    public InvalidTokenException(String message) {
        super(message);
    }
    
    public InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}