package com.deidda.booking_platform.dto.auth.request;

import com.deidda.booking_platform.validation.MaxUtf8Bytes;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank
    @Email
    @Size(max = 255)
    String email,

    @NotBlank
    @Size(min = 8)
    @MaxUtf8Bytes(72)
    String password
) {}
