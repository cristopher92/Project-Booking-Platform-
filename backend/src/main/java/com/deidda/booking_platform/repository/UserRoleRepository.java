package com.deidda.booking_platform.repository;

import com.deidda.booking_platform.entity.UserRole;
import com.deidda.booking_platform.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
    boolean existsById(UserRoleId id);
}
