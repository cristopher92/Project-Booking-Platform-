package com.deidda.booking_platform.repository;

import com.deidda.booking_platform.entity.Role;
import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.enums.HostStatus;
import com.deidda.booking_platform.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    /** Finds a user by email address. */
    Optional<User> findByEmail(String email);
    /** Finds a user by phone number. */
    Optional<User> findByPhone(String phone);
    /** Returns users filtered by host status. */
    Page<User> findByHostStatus(HostStatus hostStatus,  Pageable pageable);
    /** Returns users filtered by account status. */
    Page<User> findByUserStatus(UserStatus userStatus,   Pageable pageable);
    /** Checks whether an email address is already registered. */
    boolean existsByEmail(String email);
    /** Checks whether a phone number is already registered. */
    boolean existsByPhone(String phone);

}
