package com.deidda.booking_platform.dto.auth.response;

import com.deidda.booking_platform.dto.user.response.UserResponse;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponse user
) {
}
