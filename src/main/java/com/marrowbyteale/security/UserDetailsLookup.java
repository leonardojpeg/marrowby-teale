package com.marrowbyteale.security;

import com.marrowbyteale.account.User;
import com.marrowbyteale.account.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/**
 * Loads a login by normalised email. The {@link UserDetails} name is the user id, and it always reports itself
 * enabled: {@code DaoAuthenticationProvider} checks that before the password, which would reveal a disabled
 * account to any password; {@code LoginService} checks it after the password instead (design §6.2 step 3).
 */
@Component
public class UserDetailsLookup implements UserDetailsService {

    private final UserRepository users;

    public UserDetailsLookup(UserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        User user = users.findByEmail(User.normaliseEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("No such login."));
        return org.springframework.security.core.userdetails.User.withUsername(Long.toString(user.getId()))
                .password(user.getPasswordHash())
                .authorities(user.getRole().authority())
                .build();
    }
}
