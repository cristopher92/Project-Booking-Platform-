package com.deidda.booking_platform.service;

import com.deidda.booking_platform.dto.auth.response.LoginResponse;
import com.deidda.booking_platform.dto.user.response.UserResponse;
import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.exception.user.UserNotFoundException;
import com.deidda.booking_platform.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

import java.time.Instant;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtEncoder jwtEncoder;


    public AuthenticationService(AuthenticationManager authenticationManager, UserRepository userRepository, JwtEncoder jwtEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtEncoder = jwtEncoder;
    }

    /** Authenticates credentials and creates a JWT response. */
    @Transactional(readOnly = true)
    public LoginResponse login(String email, String password){
        UsernamePasswordAuthenticationToken token = UsernamePasswordAuthenticationToken.unauthenticated(email, password);
        Authentication authentication = authenticationManager.authenticate(token);
        UserDetails user = (UserDetails) authentication.getPrincipal();
        String userEmail = user.getUsername();
        User userEntity = userRepository.findByEmail(userEmail).orElseThrow(
                () -> new UserNotFoundException("Email or password invalid")
        );

        UserResponse userResponse = this.mapUserToUserResponse(userEntity);

        String accessToken = generateToken(userEntity);

        return new LoginResponse(accessToken, "Bearer", 900L, userResponse);


    }


    /** Maps a user entity to the public user response. */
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

    /** Generates a signed JWT containing the user's authorities. */
    private String generateToken(User user) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("booking-platform")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .subject(user.getId().toString())
                .id(UUID.randomUUID().toString())
                .claim("authorities", user.getUserRoles().stream()
                        .map(userRole -> userRole.getRole().getName().name())
                        .toList())
                .build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }



}
