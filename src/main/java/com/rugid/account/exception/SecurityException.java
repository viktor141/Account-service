package com.rugid.account.exception;

public sealed class SecurityException extends RuntimeException 
    permits UnauthorizedException, ForbiddenException, InvalidTokenException, AuthenticationFailedException {
    
    protected SecurityException(String message) {
        super(message);
    }
    
    protected SecurityException(String message, Throwable cause) {
        super(message, cause);
    }
}