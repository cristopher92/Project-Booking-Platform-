package com.deidda.booking_platform.service.user;

import com.deidda.booking_platform.dto.user.response.UserResponse;
import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.exception.user.UserNotFoundException;
import com.deidda.booking_platform.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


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
                () -> new UserNotFoundException(id));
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


    /**
     * Finds all users and maps them to responses.
     *
     * @return the user responses, or an empty list if no users exist
     */
    public List<UserResponse> findAll() {
        List<User> users = userRepository.findAll();

        List<UserResponse> userResponses = new ArrayList<>();
        if (users.isEmpty()) {
            return userResponses;
        }
        for (User user : users) {
            userResponses.add(new UserResponse(
                    user.getId(),
                    user.getFirstName(),
                    user.getLastName(),
                    user.getEmail(),
                    user.getPhone(),
                    user.getUserStatus(),
                    user.getHostStatus(),
                    user.getCreatedAt()
            ));
        }
        return userResponses;
    }




}
