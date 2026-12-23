package com.deidda.booking_platform.controller.auth;

import com.deidda.booking_platform.dto.auth.request.LoginRequest;
import com.deidda.booking_platform.dto.auth.response.LoginResponse;
import com.deidda.booking_platform.dto.user.response.UserResponse;
import com.deidda.booking_platform.service.AuthenticationService;
import com.deidda.booking_platform.service.user.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserService userService;

    public AuthenticationController(AuthenticationService authenticationService, UserService userService) {
        this.authenticationService = authenticationService;
        this.userService = userService;
    }

    /** Authenticates a user and returns an access token. */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest) {
       return  this.authenticationService.login(loginRequest.email(), loginRequest.password());
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return userService.findById(userId);
    }


}
