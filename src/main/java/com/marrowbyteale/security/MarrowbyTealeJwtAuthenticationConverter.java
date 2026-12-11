package com.marrowbyteale.security;

import com.marrowbyteale.account.User;
import com.marrowbyteale.account.UserRepository;
import java.util.List;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

/**
 * Runs after the signature, issuer and expiry checks (design §6.2): the user must still exist and be enabled, and
 * the authorities come from the current role in the database. The principal is a {@link MarrowbyTealePrincipal},
 * not the {@link Jwt}, so {@code @AuthenticationPrincipal MarrowbyTealePrincipal} works in controllers.
 */
@Component
public class MarrowbyTealeJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserRepository users;

    public MarrowbyTealeJwtAuthenticationConverter(UserRepository users) {
        this.users = users;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        long userId;
        try {
            userId = Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new InvalidBearerTokenException("Invalid token subject.");
        }
        User user = users.findById(userId)
                .filter(User::isEnabled)
                .orElseThrow(() -> new InvalidBearerTokenException("Unknown or disabled user."));
        return UsernamePasswordAuthenticationToken.authenticated(new MarrowbyTealePrincipal(userId), jwt,
                List.of(new SimpleGrantedAuthority(user.getRole().authority())));
    }
}
