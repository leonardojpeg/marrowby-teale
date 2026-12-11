package com.marrowbyteale.security;

import com.marrowbyteale.common.RandomSource;
import com.marrowbyteale.common.config.AuthProperties;
import java.time.Duration;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * The HMAC-SHA256 key and Spring Security's Nimbus encoder and decoder (design §6.2). No token code is written by
 * hand. With no {@code MARROWBYTEALE_JWT_SECRET} the key is random per start, so tokens die with the process.
 */
@Configuration
public class JwtConfig {

    public static final String ISSUER = "marrowby-teale";
    private static final int MIN_KEY_BYTES = 32;
    private static final Logger log = LoggerFactory.getLogger(JwtConfig.class);

    @Bean
    SecretKey jwtSigningKey(AuthProperties properties, RandomSource randomSource) {
        String secret = properties.jwtSecret();
        byte[] keyBytes;
        if (secret == null || secret.isBlank()) {
            keyBytes = new byte[MIN_KEY_BYTES];
            randomSource.nextBytes(keyBytes);
            log.info("No JWT secret configured; using a random signing key for this run.");
        } else {
            try {
                keyBytes = Base64.getDecoder().decode(secret.strip());
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("marrowbyteale.auth.jwt-secret is not valid Base64.");
            }
            if (keyBytes.length < MIN_KEY_BYTES) {
                throw new IllegalStateException("marrowbyteale.auth.jwt-secret must decode to at least 32 bytes.");
            }
        }
        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSigningKey) {
        return NimbusJwtEncoder.withSecretKey(jwtSigningKey).algorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtSigningKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSigningKey).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(Duration.ofSeconds(30)),
                new JwtIssuerValidator(ISSUER)));
        return decoder;
    }
}
