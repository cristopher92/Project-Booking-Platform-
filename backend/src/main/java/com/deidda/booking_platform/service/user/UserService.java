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
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;



@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;



    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, RoleRepository roleRepository, UserRoleRepository userRoleRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }



    /**
     * Finds a user by ID and maps the user to a response.
     *
     * @param id ID of the user to find; must be positive
     * @return the response containing the user's details
     * @throws IllegalArgumentException if {@code id} is {@code null} or not positive
     * @throws UserNotFoundException if no user with the given ID exists
     */
    public UserResponse findById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid id");
        }
        User user =  userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id));
        return mapUserToUserResponse(user);
    }

    public UserResponse findByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email");
        }
        User user = userRepository.findByEmail(email).orElseThrow(
                () -> new UserNotFoundException("User not found with email: " + email)
        );

        return mapUserToUserResponse(user);

    }


    public UserResponse findByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Invalid phone number");
        }
        User user = userRepository.findByPhone(phone).orElseThrow(
                () -> new UserNotFoundException("User not found with phone: " + phone)
        );
        return mapUserToUserResponse(user);
    }

    public Page<UserResponse> findAll(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return userRepository.findAll(pageable)
                .map(this::mapUserToUserResponse);
    }


    public Page<UserResponse> findAllByHostStatus(HostStatus hostStatus, Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return userRepository.findByHostStatus(hostStatus, pageable)
                .map(this::mapUserToUserResponse);
    }

    public Page<UserResponse> findAllByUserStatus(UserStatus userStatus, Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return userRepository.findByUserStatus(userStatus, pageable)
                .map(this::mapUserToUserResponse);
    }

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
        if ( email== null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email");
        }
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistEsception(email);
        }
        String phone = userRequest.phone();
        if ( phone == null || phone.isBlank()) {
            phone = null;
        } else if ( userRepository.existsByPhone(phone)) {
            throw new PhoneAlreadyExistEsception(phone);
        }
        String password = userRequest.password();
        if ( password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid password");
        }

        String encryptPassword = passwordEncoder.encode(password);
        User user = new User(
                firstName,
                lastName,
                email,
                encryptPassword,
                phone,
                null
        );

        Role role  = roleRepository.findByName(RoleName.USER).orElseThrow(
                () -> new RoleNotFoundException("Role not found: 'User'" )
        );

        User savedUser =  userRepository.save(user);

        addRoleToUser(savedUser.getId(), RoleName.USER);

        return mapUserToUserResponse(savedUser);
    }


    @Transactional
    public UserResponse requestHostUpgrade(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user id");
        }

        User user = userRepository.findById(userId).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + userId)
        );

        if (user.getHostStatus() != null) {
            throw new IllegalStateException("Host request already exists for user: " + userId);
        }

        user.setHostStatus(HostStatus.PENDING);
        userRepository.save(user);
        addRoleToUser(userId, RoleName.HOST);

        return mapUserToUserResponse(user);
    }




    @Transactional
    public boolean addRoleToUser(Long userId, RoleName roleName) {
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
        return true;

    }


    private UserResponse mapUserToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getUserStatus(),
                user.getHostStatus(),
                user.getCreatedAt()
        );
    }



}
