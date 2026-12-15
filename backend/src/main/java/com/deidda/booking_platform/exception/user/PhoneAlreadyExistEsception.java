package com.deidda.booking_platform.exception.user;

public class PhoneAlreadyExistEsception extends RuntimeException {
    public PhoneAlreadyExistEsception(String phone) {
        super("This phone number already exists: " + phone);
    }
}
