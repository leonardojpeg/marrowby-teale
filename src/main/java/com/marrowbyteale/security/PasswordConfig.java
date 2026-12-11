package com.marrowbyteale.security;

import com.marrowbyteale.common.config.AuthProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** BCrypt (strength 12, 4 in tests) and the framework's {@link DaoAuthenticationProvider} for logins (design §6.2). */
@Configuration
public class PasswordConfig {

    @Bean
    PasswordEncoder passwordEncoder(AuthProperties properties) {
        return new BCryptPasswordEncoder(properties.bcryptStrength());
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsLookup userDetailsLookup, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsLookup);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}
