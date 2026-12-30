package com.deidda.booking_platform.service.user;

import com.deidda.booking_platform.entity.Role;
import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.entity.UserRole;
import com.deidda.booking_platform.enums.HostStatus;
import com.deidda.booking_platform.enums.RoleName;
import com.deidda.booking_platform.enums.UserStatus;
import com.deidda.booking_platform.repository.RoleRepository;
import com.deidda.booking_platform.repository.UserRepository;
import com.deidda.booking_platform.repository.UserRoleRepository;
import com.deidda.booking_platform.service.security.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceAuthorizationTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private UserRoleRepository userRoleRepository;
    @Mock
    private CurrentUserService currentUserService;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(
                userRepository,
                passwordEncoder,
                roleRepository,
                userRoleRepository,
                currentUserService
        );
    }

    @Test
    void ownerCanUpdateFirstNameButOtherUserCannot() {
        User user = user(1L);
        when(currentUserService.isAdmin()).thenReturn(false);
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.updateFirstName(1L, "Updated");

        assertEquals("Updated", user.getFirstName());
        assertThrows(AccessDeniedException.class,
                () -> userService.updateFirstName(2L, "Rejected"));
        verify(userRepository, never()).findById(2L);
    }

    @Test
    void adminCanUpdateEmailAndPhoneOfAnotherUser() {
        User user = user(2L);
        when(currentUserService.isAdmin()).thenReturn(true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.existsByPhone("+391234567890")).thenReturn(false);

        userService.updateEmail(2L, "new@example.com");
        userService.updatePhone(2L, "+391234567890");

        assertEquals("new@example.com", user.getEmail());
        assertEquals("+391234567890", user.getPhone());
    }

    @Test
    void authenticatedUserCanChangeOwnPassword() {
        User user = user(1L);
        user.setPassword("old-hash");
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old-password", "old-hash")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");

        userService.changeCurrentUserPassword("old-password", "new-password");

        assertEquals("new-hash", user.getPassword());
        assertNotEquals("old-password", user.getPassword());
        verify(passwordEncoder).encode("new-password");
    }

    @Test
    void incorrectCurrentPasswordDoesNotChangeHash() {
        User user = user(1L);
        user.setPassword("old-hash");
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "old-hash")).thenReturn(false);

        assertThrows(com.deidda.booking_platform.exception.user.InvalidPasswordException.class,
                () -> userService.changeCurrentUserPassword("wrong-password", "new-password"));

        assertEquals("old-hash", user.getPassword());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void invalidNewPasswordIsRejectedBeforePasswordIsReadOrWritten() {
        when(currentUserService.getCurrentUserId()).thenReturn(1L);

        assertThrows(IllegalArgumentException.class,
                () -> userService.changeCurrentUserPassword("old-password", "short"));

        verify(userRepository, never()).findById(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void unauthenticatedPasswordChangeCannotResolveAnAccount() {
        when(currentUserService.getCurrentUserId())
                .thenThrow(new IllegalStateException("No authenticated JWT user found"));

        assertThrows(IllegalStateException.class,
                () -> userService.changeCurrentUserPassword("old-password", "new-password"));
        verify(userRepository, never()).findById(any());
    }

    @Test
    void hostUpgradeIsPendingWithoutAssigningHostRole() {
        User user = user(1L);
        when(currentUserService.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.requestHostUpgrade(1L);

        assertEquals(HostStatus.PENDING, user.getHostStatus());
        verify(roleRepository, never()).findByName(RoleName.HOST);
        verify(userRoleRepository, never()).save(any(UserRole.class));
    }

    @Test
    void hostUpgradeForAnotherUserIsDenied() {
        when(currentUserService.getCurrentUserId()).thenReturn(1L);

        assertThrows(AccessDeniedException.class,
                () -> userService.requestHostUpgrade(2L));
        verify(userRepository, never()).findById(any());
    }

    @Test
    void approvingPendingRequestAssignsHostRole() {
        User user = user(2L);
        Role hostRole = new Role(RoleName.HOST);
        hostRole.setId(7L);
        when(currentUserService.isAdmin()).thenReturn(true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName(RoleName.HOST)).thenReturn(Optional.of(hostRole));
        when(userRoleRepository.existsById(any())).thenReturn(false);

        userService.updateHostStatus(2L, HostStatus.APPROVED);

        assertEquals(HostStatus.APPROVED, user.getHostStatus());
        verify(userRoleRepository).save(any(UserRole.class));
    }

    @Test
    void rejectingRequestDoesNotAssignHostRole() {
        User user = user(2L);
        when(currentUserService.isAdmin()).thenReturn(true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        userService.updateHostStatus(2L, HostStatus.REJECTED);

        assertEquals(HostStatus.REJECTED, user.getHostStatus());
        verify(roleRepository, never()).findByName(RoleName.HOST);
    }

    @Test
    void nonAdminCannotRunAdministrativeOperations() {
        when(currentUserService.isAdmin()).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                () -> userService.addRoleToUser(2L, RoleName.HOST));
        assertThrows(AccessDeniedException.class,
                () -> userService.updateUserStatus(2L, UserStatus.SUSPENDED));
        assertThrows(AccessDeniedException.class,
                () -> userService.deleteUserByID(2L));
    }

    private User user(Long id) {
        User user = new User("First", "Last", "user" + id + "@example.com", "encoded", null, null);
        user.setId(id);
        return user;
    }
}
