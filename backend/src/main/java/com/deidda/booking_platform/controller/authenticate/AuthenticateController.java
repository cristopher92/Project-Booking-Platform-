package com.deidda.booking_platform.controller.authenticate;

import com.deidda.booking_platform.dto.auth.request.LoginRequest;
import com.deidda.booking_platform.dto.user.response.UserResponse;
import com.deidda.booking_platform.service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthenticateController {

    private final AuthenticationService authenticationService;

    public AuthenticateController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }
/*
    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest loginRequest) {
       return  this.authenticationService.login(loginRequest.email(), loginRequest.password());
    }
*/
}
