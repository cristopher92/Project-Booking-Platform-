package com.deidda.booking_platform.exception.user;

public class EmailAlreadyExistException extends RuntimeException {
    public EmailAlreadyExistException(String email) {
        super("This email already exists: " + email);
    }
}
