package com.deidda.booking_platform.dto.user.request;

import com.deidda.booking_platform.validation.MaxUtf8Bytes;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Credentials required to change the password of the authenticated user. */
public record ChangePasswordRequest(
        @NotBlank
        @MaxUtf8Bytes(72)
        String currentPassword,

        @NotBlank
        @Size(min = 8)
        @MaxUtf8Bytes(72)
        String newPassword
) {
}
