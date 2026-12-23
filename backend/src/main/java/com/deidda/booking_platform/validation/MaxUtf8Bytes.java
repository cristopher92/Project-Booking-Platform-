package com.deidda.booking_platform.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = MaxUtf8BytesValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxUtf8Bytes {


    /** Returns the validation message. */
    String message() default "Value exceeds the maximum allowed UTF-8 byte length";
    /** Returns the validation groups. */
    Class<?>[] groups() default {};

    /** Returns the validation payload types. */
    Class<? extends Payload>[] payload() default {};

    /** Returns the maximum allowed UTF-8 length in bytes. */
    int value();
}
