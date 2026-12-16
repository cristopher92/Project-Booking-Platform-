package com.deidda.booking_platform.exception.user;

public class UserRoleAlreadyExistException extends RuntimeException {
    public UserRoleAlreadyExistException(String message) {
        super(message);
    }
}
