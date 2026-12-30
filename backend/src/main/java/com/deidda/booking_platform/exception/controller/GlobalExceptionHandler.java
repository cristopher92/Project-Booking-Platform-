package com.deidda.booking_platform.exception.controller;

import com.deidda.booking_platform.enums.ErrorCode;
import com.deidda.booking_platform.exception.user.EmailAlreadyExistException;
import com.deidda.booking_platform.exception.user.PhoneAlreadyExistException;
import com.deidda.booking_platform.exception.user.RoleNotFoundException;
import com.deidda.booking_platform.exception.user.UserNotFoundException;
import com.deidda.booking_platform.exception.user.UserRoleAlreadyExistException;
import com.deidda.booking_platform.exception.user.InvalidPasswordException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;


@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Builds a problem response for a missing user. */
    @ExceptionHandler(UserNotFoundException.class)
    public ProblemDetail handleUserNotFoundException(UserNotFoundException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
        problem.setTitle("User not found");
        problem.setType(URI.create("/problems/user-not-found"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.USER_NOT_FOUND.name());
        return problem;
    }



    /** Builds a problem response for invalid request arguments. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        problem.setTitle("Invalid request");
        problem.setType(URI.create("/problems/invalid-request"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.INVALID_REQUEST.name());

        return problem;
    }

    /** Builds a problem response for a duplicate email address. */
    @ExceptionHandler(EmailAlreadyExistException.class)
    public ProblemDetail handleEmailAlreadyExistException(EmailAlreadyExistException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
        problem.setTitle("Email already exists");
        problem.setType(URI.create("/problems/email-already-exists"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.EMAIL_ALREADY_EXISTS.name());
        return problem;
    }

    /** Builds a problem response for a duplicate phone number. */
    @ExceptionHandler(PhoneAlreadyExistException.class)
    public ProblemDetail handlePhoneAlreadyExistException(PhoneAlreadyExistException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
        problem.setTitle("Phone already exists");
        problem.setType(URI.create("/problems/phone-already-exists"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.PHONE_ALREADY_EXISTS.name());
        return problem;
    }

    /** Builds a problem response for missing role configuration. */
    @ExceptionHandler(RoleNotFoundException.class)
    public ProblemDetail handleRoleNotFoundException(RoleNotFoundException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Required role configuration is missing"
        );
        problem.setTitle("Internal configuration error");
        problem.setType(URI.create("/problems/configuration-error"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.ROLE_NOT_FOUND.name());
        return problem;
    }

    /** Builds a problem response for a duplicate user-role assignment. */
    @ExceptionHandler(UserRoleAlreadyExistException.class)
    public ProblemDetail handleUserRoleAlreadyExistException(UserRoleAlreadyExistException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
        problem.setTitle("User role already exists");
        problem.setType(URI.create("/problems/user-role-already-exists"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.USER_ROLE_ALREADY_EXISTS.name());
        return problem;
    }

    /** Builds a problem response for an incorrect current password. */
    @ExceptionHandler(InvalidPasswordException.class)
    public ProblemDetail handleInvalidPasswordException(
            InvalidPasswordException ex,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "The current password is incorrect"
        );
        problem.setTitle("Invalid password");
        problem.setType(URI.create("/problems/invalid-password"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.INVALID_PASSWORD.name());
        return problem;
    }

    /** Builds a conflict response when a referenced resource cannot be deleted. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "The user cannot be deleted because it is referenced by other resources"
        );
        problem.setTitle("Resource has dependencies");
        problem.setType(URI.create("/problems/resource-dependencies"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.RESOURCE_CONFLICT.name());
        return problem;
    }

    /** Builds a problem response containing field-level validation errors. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "One or more fields are invalid"
        );
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.getDefaultMessage() != null
                                ? error.getDefaultMessage()
                                : "Invalid value",
                        (firstMessage, secondMessage) -> firstMessage
                ));

        problem.setTitle("Validation failed");
        problem.setType(URI.create("/problems/invalid-request"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.INVALID_REQUEST.name());
        problem.setProperty("fieldErrors", fieldErrors);
        return problem;
    }

    /** Builds a problem response for an incorrectly typed request parameter. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid value for parameter: " + ex.getName()
        );

        problem.setTitle("Invalid request");
        problem.setType(URI.create("/problems/invalid-request"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.INVALID_REQUEST.name());

        return problem;
    }

    /** Builds a problem response for a conflicting application state. */
    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleIllegalState(
            IllegalStateException ex,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );

        problem.setTitle("Invalid state");
        problem.setType(URI.create("/problems/invalid-state"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.RESOURCE_CONFLICT.name());

        return problem;
    }

    /** Builds a generic problem response for unexpected failures. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error while processing {}", request.getRequestURI(), ex);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred"
        );
        problem.setTitle("Internal server error");
        problem.setType(URI.create("/problems/internal-server-error"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.INTERNAL_SERVER_ERROR.name());
        return problem;
    }

    /** Builds a problem response for an authenticated user without permission. */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDeniedException(
            AccessDeniedException ex,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                ex.getMessage()
        );
        problem.setTitle("Access denied");
        problem.setType(URI.create("/problems/access-denied"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("errorCode", ErrorCode.ACCESS_DENIED.name());
        return problem;
    }


    /** Builds a problem response for failed authentication. */
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );

        problem.setTitle("Authentication failed");
        problem.setType(URI.create("/problems/authentication-failed"));
        problem.setInstance(URI.create(request.getRequestURI()));

        return problem;
    }
}
