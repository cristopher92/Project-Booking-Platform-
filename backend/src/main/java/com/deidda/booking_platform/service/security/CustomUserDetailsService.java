package com.deidda.booking_platform.service.security;

import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.enums.UserStatus;
import com.deidda.booking_platform.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Loads application users from the repository for Spring Security authentication.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Finds the user associated with the supplied email and returns their security details.
     *
     * @param email the email address used as the username
     * @return the user's Spring Security details
     * @throws UsernameNotFoundException if no user exists for the email
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(email));

        List<SimpleGrantedAuthority> grantedAuthorities = user.getUserRoles()
                .stream().map(roleName ->
                        roleName.getRole().getName() )
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name())).toList();


        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(grantedAuthorities)
                .disabled(!userIsActive(user))
                .build();
    }

    private boolean userIsActive(User user) {
        return user.getUserStatus() == UserStatus.ACTIVE;
    }
}
