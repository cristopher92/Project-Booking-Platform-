package com.deidda.booking_platform.repository;

import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.enums.HostStatus;
import com.deidda.booking_platform.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);
    List<User> findByHostStatus(HostStatus hostStatus);
    List<User> findByUserStatus(UserStatus userStatus);
}
