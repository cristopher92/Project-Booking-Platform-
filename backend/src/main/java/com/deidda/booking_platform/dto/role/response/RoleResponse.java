package com.deidda.booking_platform.dto.role.response;

import com.deidda.booking_platform.enums.RoleName;

public record RoleResponse(
        Long id,
        RoleName name
) {
}
