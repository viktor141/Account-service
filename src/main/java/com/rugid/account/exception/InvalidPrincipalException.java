package com.rugid.account.exception;

public class InvalidPrincipalException
        extends IllegalArgumentException {

    public InvalidPrincipalException() {
    }

    public InvalidPrincipalException(String s) {
        super(s);
    }

    public InvalidPrincipalException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidPrincipalException(Throwable cause) {
        super(cause);
    }

}
