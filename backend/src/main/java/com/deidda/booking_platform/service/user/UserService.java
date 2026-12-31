package com.deidda.booking_platform.service.user;

import com.deidda.booking_platform.dto.user.request.UserRegistrationRequest;
import com.deidda.booking_platform.dto.user.response.UserResponse;
import com.deidda.booking_platform.entity.Role;
import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.entity.UserRole;
import com.deidda.booking_platform.entity.UserRoleId;
import com.deidda.booking_platform.enums.HostStatus;
import com.deidda.booking_platform.enums.RoleName;
import com.deidda.booking_platform.enums.UserStatus;
import com.deidda.booking_platform.exception.user.*;
import com.deidda.booking_platform.repository.RoleRepository;
import com.deidda.booking_platform.repository.UserRepository;
import com.deidda.booking_platform.repository.UserRoleRepository;
import com.deidda.booking_platform.service.security.CurrentUserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;


@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final CurrentUserService currentUserService;



    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, RoleRepository roleRepository, UserRoleRepository userRoleRepository, CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.currentUserService = currentUserService;
    }


    /*************************
     *      Find Users        *
     *************************/

    /**
     * Returns a page of all users.
     * @param pageable pagination and sorting settings
     * @return a page of users mapped to responses
     * @throws IllegalArgumentException if {@code pageable} is {@code null}
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> findAll(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return userRepository.findAll(pageable)
                .map(this::mapUserToUserResponse);
    }

    /**
     * Returns a page of users assigned to the specified role.
     * @param roleName the role name to filter by
     * @param pageable pagination and sorting settings
     * @return a page of users assigned to the specified role
     * @throws IllegalArgumentException if {@code roleName} or {@code pageable} is {@code null}
     * @throws RoleNotFoundException if the role is not configured
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> findAllByRole(RoleName roleName, Pageable pageable) {
        if (roleName == null) {
            throw new IllegalArgumentException("Role name cannot be null");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RoleNotFoundException(
                        "Role not found: " + roleName
                ));

        return userRoleRepository.findAllByRole(role, pageable).map(this::mapUserToUserResponse);
    }


    /**
     * Returns a page of users with the specified host status.
     * @param hostStatus the host status to filter by
     * @param pageable pagination and sorting settings
     * @return a page of users with the specified host status
     * @throws IllegalArgumentException if {@code hostStatus} or {@code pageable} is {@code null}
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> findAllByHostStatus(HostStatus hostStatus, Pageable pageable) {
        if (hostStatus == null) {
            throw new IllegalArgumentException("Host status cannot be null");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return userRepository.findByHostStatus(hostStatus, pageable)
                .map(this::mapUserToUserResponse);
    }

    /**
     * Returns a page of users with the specified account status.
     * @param userStatus the account status to filter by
     * @param pageable pagination and sorting settings
     * @return a page of users with the specified account status
     * @throws IllegalArgumentException if {@code userStatus} or {@code pageable} is {@code null}
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> findAllByUserStatus(UserStatus userStatus, Pageable pageable) {
        if (userStatus == null) {
            throw new IllegalArgumentException("User status cannot be null");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return userRepository.findByUserStatus(userStatus, pageable)
                .map(this::mapUserToUserResponse);
    }

    /**
     * Updates the host status of the specified user.
     * @param id the user's positive identifier
     * @param hostStatus the new host status
     * @throws IllegalArgumentException if the ID is not positive or the status is {@code null}
     * @throws UserNotFoundException if the user does not exist
     */
    @Transactional
    public void updateHostStatus(Long id, HostStatus hostStatus) {
        requireAdmin();
        validateUserId(id);
        if (hostStatus == null) {
            throw new IllegalArgumentException("Host status cannot be null");
        }
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        user.setHostStatus(hostStatus);
        if (hostStatus == HostStatus.APPROVED) {
            assignRoleIfMissing(user, RoleName.HOST);
        }
    }



    /**
     * Updates the account status of the specified user.
     * @param id the user's positive identifier
     * @param userStatus the new account status
     * @throws IllegalArgumentException if the ID is not positive or the status is {@code null}
     * @throws UserNotFoundException if the user does not exist
     */
    @Transactional
    public void updateUserStatus(Long id, UserStatus userStatus) {
        requireAdmin();
        validateUserId(id);
        if (userStatus == null) {
            throw new IllegalArgumentException("User status cannot be null");
        }
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        user.setUserStatus(userStatus);
    }


    /**
     * Finds a user by ID and maps the user to a response.
     *
     * @param id ID of the user to find; must be positive
     * @return the response containing the user's details
     * @throws IllegalArgumentException if {@code id} is {@code null} or not positive
     * @throws UserNotFoundException if no user with the given ID exists
     */
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid id");
        }
        User user =  userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id));
        return mapUserToUserResponse(user);
    }

    /**
     * Finds a user by email address.
     * @param email the email address to search for
     * @return the found user's details
     * @throws IllegalArgumentException if {@code email} is {@code null} or blank
     * @throws UserNotFoundException if no user with the specified email exists
     */
    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email");
        }
        String normalizedEmail = normalizeEmail(email);
        User user = userRepository.findByEmail(normalizedEmail).orElseThrow(
                () -> new UserNotFoundException("User not found with email: " + normalizedEmail)
        );

        return mapUserToUserResponse(user);

    }


    /**
     * Finds a user by phone number.
     * @param phone the phone number to search for
     * @return the found user's details
     * @throws IllegalArgumentException if {@code phone} is {@code null} or blank
     * @throws UserNotFoundException if no user with the specified phone number exists
     */
    @Transactional(readOnly = true)
    public UserResponse findByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Invalid phone number");
        }
        String normalizedPhone = normalizePhone(phone);
        User user = userRepository.findByPhone(normalizedPhone).orElseThrow(
                () -> new UserNotFoundException("User not found with phone: " + normalizedPhone)
        );
        return mapUserToUserResponse(user);
    }






    /*************************
     *      User Creation    *
     *************************/

    /**
     * Creates an account, encodes the password, and assigns the default role.
     * @param userRequest the registration details
     * @return the created user's details
     * @throws IllegalArgumentException if the request or a required field is invalid
     * @throws EmailAlreadyExistException if the email address is already in use
     * @throws PhoneAlreadyExistException if the phone number is already in use
     * @throws RoleNotFoundException if the default role is not configured
     */
    @Transactional
    public UserResponse createUser(UserRegistrationRequest userRequest) {
        if (userRequest == null) {
            throw new IllegalArgumentException("UserRegistrationRequest cannot be null");
        }
        String firstName = userRequest.firstName();
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("Invalid first name");
        }
        String lastName = userRequest.lastName();
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Invalid last name");
        }
        String email = userRequest.email();
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email");
        }
        email = normalizeEmail(email);
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistException(email);
        }
        String phone = userRequest.phone();
        phone = normalizePhone(phone);
        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new PhoneAlreadyExistException(phone);
        }
        String password = userRequest.password();
        validatePassword(password);

        String encryptPassword = passwordEncoder.encode(password);
        User user = new User(
                firstName,
                lastName,
                email,
                encryptPassword,
                phone,
                null
        );

        User savedUser =  userRepository.save(user);

        assignRoleToUser(savedUser.getId(), RoleName.USER);

        return mapUserToUserResponse(savedUser);
    }

    /** Changes the password of the currently authenticated user. */
    @Transactional
    public void changeCurrentUserPassword(String currentPassword, String newPassword) {
        Long currentUserId = currentUserService.getCurrentUserId();
        validatePassword(currentPassword, false);
        validatePassword(newPassword);

        User user = userRepository.findById(currentUserId).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + currentUserId)
        );

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new InvalidPasswordException("The current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
    }


    /**
     * Submits a host upgrade request for later administrative approval.
     * @param userId the user's positive identifier
     * @return the updated user's details
     * @throws IllegalArgumentException if the identifier is not positive
     * @throws UserNotFoundException if the user does not exist
     * @throws IllegalStateException if a host request or status already exists
     * @throws RoleNotFoundException if the host role is not configured
     */
    @Transactional
    public UserResponse requestHostUpgrade(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user id");
        }

        if (!userId.equals(currentUserService.getCurrentUserId())) {
            throw new AccessDeniedException("You can only request a host upgrade for your own account");
        }

        User user = userRepository.findById(userId).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + userId)
        );

        if (user.getHostStatus() != null) {
            throw new IllegalStateException("Host request already exists for user: " + userId);
        }

        user.setHostStatus(HostStatus.PENDING);

        return mapUserToUserResponse(user);
    }

    /**
     * Deletes the specified user.
     * @param id the user's positive identifier
     * @throws IllegalArgumentException if the identifier is not positive
     * @throws UserNotFoundException if the user does not exist
     */
    @Transactional
    public void deleteUserByID(Long id) {
        requireAdmin();
        validateUserId(id);
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        userRepository.delete(user);
    }





    /*************************
     *      Update field     *
     *************************/




    @Transactional
    public void updateFirstName(Long id, String name){
        validateUserId(id);

        if(!canManageUser(id)){
            throw new AccessDeniedException("You cannot modify another user's account");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid first name");
        }
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        user.setFirstName(name);
    }

    /**
     * Updates the user's last name.
     * @param id the user's positive identifier
     * @param name the new last name; must not be {@code null} or blank
     * @throws IllegalArgumentException if the ID or last name is invalid
     * @throws UserNotFoundException if the user does not exist
     */
    @Transactional
    public void updateLastName(Long id, String name){
        validateUserId(id);
        if(!canManageUser(id)){
            throw new AccessDeniedException("You cannot modify another user's account");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid last name");
        }
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        user.setLastName(name);
    }

    /**
     * Updates the user's email address.
     * @param id the user's positive identifier
     * @param email the new email address; must not be {@code null} or blank
     * @throws IllegalArgumentException if the ID or email address is invalid
     * @throws UserNotFoundException if the user does not exist
     */
    @Transactional
    public void updateEmail(Long id, String email){
        validateUserId(id);
        if(!canManageUser(id)){
            throw new AccessDeniedException("You cannot modify another user's account");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email");
        }
        email = normalizeEmail(email);

        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );
        if (user.getEmail().equals(email)){
            return;
        }
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistException(email);
        }

        user.setEmail(email);
    }

    /**
     * Updates the user's phone number; {@code null} removes the number.
     * @param id the user's positive identifier
     * @param phone the new phone number, or {@code null}
     * @throws IllegalArgumentException if the identifier is not positive
     * @throws UserNotFoundException if the user does not exist
     */
    @Transactional
    public void updatePhone(Long id, String phone){
        validateUserId(id);
        if(!canManageUser(id)){
            throw new AccessDeniedException("You cannot modify another user's account");
        }
        phone = normalizePhone(phone);

        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );

        if (Objects.equals(user.getPhone(), phone)){
            return;
        }
        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new PhoneAlreadyExistException(phone);
        }
        user.setPhone(phone);
    }



    /*************************
     *      Service Methods     *
     *************************/

    /**
     * Converts a user entity to the DTO returned by the service.
     * @param user the entity to convert
     * @return the user's DTO representation
     */
    private UserResponse mapUserToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getUserStatus(),
                user.getHostStatus(),
                user.getCreatedAt(),
                user.getUserRoles().stream()
                        .map(userRole -> userRole.getRole().getName())
                        .toList()
        );
    }

    /**
     * Validates that the user identifier is present and positive.
     * @param id the identifier to validate
     * @throws IllegalArgumentException if the ID is {@code null} or not positive
     */
    private void validateUserId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid user id");
        }
    }

    /** Normalizes an email address for storage and lookup. */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /** Normalizes a phone number and converts blank values to {@code null}. */
    private String normalizePhone(String phone) {
        if (phone == null) {
            return null;
        }
        String normalizedPhone = phone.trim();
        return normalizedPhone.isEmpty() ? null : normalizedPhone;
    }

    private void validatePassword(String password) {
        validatePassword(password, true);
    }

    private void validatePassword(String password, boolean requireMinimumLength) {
        if (password == null || password.isBlank()
                || (requireMinimumLength && password.length() < 8)
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Invalid password");
        }
    }


    /**
     * Assigns a role to a user.
     * @param userId the user's identifier
     * @param roleName the name of the role to assign
     * @throws RoleNotFoundException if the role does not exist
     * @throws UserNotFoundException if the user does not exist
     * @throws UserRoleAlreadyExistException if the user already has the role
     */
    @Transactional
    public void addRoleToUser(Long userId, RoleName roleName) {
        requireAdmin();
        assignRoleToUser(userId, roleName);
    }

    private void assignRoleToUser(Long userId, RoleName roleName) {
        validateUserId(userId);
        if (roleName == null) {
            throw new IllegalArgumentException("Role name cannot be null");
        }
        Role role  = roleRepository.findByName(roleName).orElseThrow(
                () -> new RoleNotFoundException("Role not found: " + roleName )
        );

        User user = userRepository.findById(userId).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + userId)
        );
        UserRoleId userRoleId = new UserRoleId(user.getId(), role.getId());
        if (userRoleRepository.existsById(userRoleId)) {
            throw new UserRoleAlreadyExistException("User already has this role");
        }
        UserRole userRole = new UserRole(role);
        user.addUserRole(userRole);
        userRoleRepository.save(userRole);

    }

    private void assignRoleIfMissing(User user, RoleName roleName) {
        Role role = roleRepository.findByName(roleName).orElseThrow(
                () -> new RoleNotFoundException("Role not found: " + roleName)
        );
        UserRoleId userRoleId = new UserRoleId(user.getId(), role.getId());
        if (userRoleRepository.existsById(userRoleId)) {
            return;
        }
        UserRole userRole = new UserRole(role);
        user.addUserRole(userRole);
        userRoleRepository.save(userRole);
    }

    private boolean canManageUser(Long userId) {
        return currentUserService.isAdmin()
                || userId.equals(currentUserService.getCurrentUserId());
    }

    private void requireAdmin() {
        if (!currentUserService.isAdmin()) {
            throw new AccessDeniedException("Administrator authority required");
        }
    }



}
