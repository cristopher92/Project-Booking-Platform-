package com.deidda.booking_platform.exception.user;

/** Indicates that the supplied current password does not match the account. */
public class InvalidPasswordException extends RuntimeException {
    public InvalidPasswordException(String message) {
        super(message);
    }
}
