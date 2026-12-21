package com.deidda.booking_platform.exception.user;

public class PhoneAlreadyExistException extends RuntimeException {
    public PhoneAlreadyExistException(String phone) {
        super("This phone number already exists: " + phone);
    }
}
