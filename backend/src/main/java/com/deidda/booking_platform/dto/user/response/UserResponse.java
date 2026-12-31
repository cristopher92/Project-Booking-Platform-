package com.deidda.booking_platform.dto.user.response;

import com.deidda.booking_platform.enums.HostStatus;
import com.deidda.booking_platform.enums.RoleName;
import com.deidda.booking_platform.enums.UserStatus;

import java.time.OffsetDateTime;
import java.util.List;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        UserStatus userStatus,
        HostStatus hostStatus,
        OffsetDateTime createdAt,
        List<RoleName> roles) {
}
