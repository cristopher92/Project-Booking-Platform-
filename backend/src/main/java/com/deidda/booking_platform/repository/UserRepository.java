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

    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);
    Page<User> findByHostStatus(HostStatus hostStatus,  Pageable pageable);
    Page<User> findByUserStatus(UserStatus userStatus,   Pageable pageable);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);

}
