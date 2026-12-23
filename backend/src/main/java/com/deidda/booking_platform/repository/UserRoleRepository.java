package com.deidda.booking_platform.repository;

import com.deidda.booking_platform.entity.Role;
import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.entity.UserRole;
import com.deidda.booking_platform.entity.UserRoleId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
    /** Checks whether a user-role assignment exists. */
    boolean existsById(UserRoleId id);
    /** Returns users assigned to a role. */
    Page<User> findAllByRole(Role role, Pageable pageable);
}
