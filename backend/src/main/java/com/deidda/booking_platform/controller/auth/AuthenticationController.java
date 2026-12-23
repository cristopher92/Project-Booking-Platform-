package com.deidda.booking_platform.controller.auth;

import com.deidda.booking_platform.dto.auth.request.LoginRequest;
import com.deidda.booking_platform.dto.auth.response.LoginResponse;
import com.deidda.booking_platform.service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /** Authenticates a user and returns an access token. */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest) {
        int a = 2;
       return  this.authenticationService.login(loginRequest.email(), loginRequest.password());
    }

}
