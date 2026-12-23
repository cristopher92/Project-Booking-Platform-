package com.deidda.booking_platform.repository;

import com.deidda.booking_platform.entity.Role;
import com.deidda.booking_platform.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface RoleRepository extends JpaRepository<Role, Long> {
    /** Finds a role by its name. */
    Optional<Role> findByName(RoleName name);
}
