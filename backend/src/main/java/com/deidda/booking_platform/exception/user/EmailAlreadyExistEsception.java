package com.deidda.booking_platform.exception.user;

public class EmailAlreadyExistEsception extends RuntimeException {
    public EmailAlreadyExistEsception(String email) {
        super("This email already exists: " + email);
    }
}
