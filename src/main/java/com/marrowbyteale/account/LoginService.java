package com.marrowbyteale.account;

import com.marrowbyteale.account.dto.LoginRequest;
import com.marrowbyteale.account.dto.SessionResponse;
import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.common.validation.PasswordValidator;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

/**
 * Login with email and password through the framework's {@code DaoAuthenticationProvider} (design §6.2). A disabled
 * account is reported only after a correct password; any other failure is the same {@code INVALID_CREDENTIALS}.
 */
@Service
public class LoginService {

    private static final Logger log = LoggerFactory.getLogger(LoginService.class);

    private final AuthenticationManager authenticationManager;
    private final UserRepository users;
    private final AccountService accountService;

    public LoginService(AuthenticationManager authenticationManager, UserRepository users,
            AccountService accountService) {
        this.authenticationManager = authenticationManager;
        this.users = users;
        this.accountService = accountService;
    }

    public SessionResponse login(LoginRequest request) {
        // BCrypt cannot compare more than 72 bytes, and no stored password is longer, so it cannot match.
        if (request.password().getBytes(StandardCharsets.UTF_8).length > PasswordValidator.MAX_BYTES) {
            throw invalidCredentials();
        }
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        } catch (AuthenticationException e) {
            log.info("Login failed");
            throw invalidCredentials();
        }
        long userId = Long.parseLong(authentication.getName());
        User user = users.findById(userId).orElseThrow(LoginService::invalidCredentials);
        if (!user.isEnabled()) {
            log.info("Login refused for disabled user {}", userId);
            throw new MarrowbyTealeException(ProblemCode.ACCOUNT_DISABLED, "This account has been disabled.");
        }
        return accountService.session(userId);
    }

    private static MarrowbyTealeException invalidCredentials() {
        return new MarrowbyTealeException(ProblemCode.INVALID_CREDENTIALS, "Wrong email or password.");
    }
}
