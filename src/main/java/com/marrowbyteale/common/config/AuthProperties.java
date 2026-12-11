package com.marrowbyteale.common.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * {@code marrowbyteale.auth.*}. {@code jwtSecret} is Base64 of at least 32 bytes, or empty for a random key per
 * start; {@code JwtConfig} checks it.
 */
@Validated
@ConfigurationProperties("marrowbyteale.auth")
public record AuthProperties(
        @Min(1) @Max(1440) int accessTokenMinutes,
        @Min(4) @Max(31) int bcryptStrength,
        String jwtSecret) {
}
