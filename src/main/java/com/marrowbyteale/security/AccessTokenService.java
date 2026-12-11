package com.marrowbyteale.security;

import com.marrowbyteale.common.GameClock;
import com.marrowbyteale.common.config.AuthProperties;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * Issues the Bearer access token: claims {@code iss}, {@code sub} (the user id), {@code iat}, {@code exp}. No role
 * claim, because the role is read from the database on every request, so a role change applies at once.
 */
@Service
public class AccessTokenService {

    private final JwtEncoder encoder;
    private final GameClock clock;
    private final Duration lifetime;

    public AccessTokenService(JwtEncoder encoder, GameClock clock, AuthProperties properties) {
        this.encoder = encoder;
        this.clock = clock;
        this.lifetime = Duration.ofMinutes(properties.accessTokenMinutes());
    }

    public AccessToken issue(long userId) {
        Instant now = clock.now();
        Instant expiresAt = now.plus(lifetime);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(JwtConfig.ISSUER)
                .subject(Long.toString(userId))
                .issuedAt(now)
                .expiresAt(expiresAt)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        String value = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AccessToken(value, expiresAt);
    }

    public record AccessToken(String value, Instant expiresAt) {
    }
}
