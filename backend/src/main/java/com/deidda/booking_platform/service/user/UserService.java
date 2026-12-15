package com.deidda.booking_platform.service.user;

import com.deidda.booking_platform.dto.user.request.UserRegistrationRequest;
import com.deidda.booking_platform.dto.user.response.UserResponse;
import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.enums.HostStatus;
import com.deidda.booking_platform.enums.UserStatus;
import com.deidda.booking_platform.exception.user.EmailAlreadyExistEsception;
import com.deidda.booking_platform.exception.user.PhoneAlreadyExistEsception;
import com.deidda.booking_platform.exception.user.UserNotFoundException;
import com.deidda.booking_platform.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;



@Service
public class UserService {
    private final UserRepository userRepository;


    /**
     * Creates a user service backed by the given repository.
     *
     * @param userRepository repository used to retrieve users
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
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

    public User saveUser(UserRegistrationRequest userRequest) {
        if (userRequest == null) {
            throw new IllegalArgumentException("UserRegistrationRequest cannot be null");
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

        //TODO mettere encrypt
        //String encryptPassword =

        /*
        TODO 5	Salvataggio User	UserRepository
	    Recupero ruolo USER	RoleRepository
	    Creazione UserRole	Service
	    Salvataggio UserRole	UserRoleRepository
        Conversione User → UserResponse	Mapper privato
         */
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
