package com.deidda.booking_platform.controller;

import com.deidda.booking_platform.dto.user.request.UserRegistrationRequest;
import com.deidda.booking_platform.dto.user.response.UserResponse;
import com.deidda.booking_platform.service.user.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;


    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/users")
    public UserResponse createUser(@Valid @RequestBody UserRegistrationRequest userRequest) {
        return userService.createUser(userRequest);
    }

    @GetMapping("/users")
    public Page<UserResponse> getUsers(Pageable pageable) {
        return userService.findAll(pageable);
    }


}
