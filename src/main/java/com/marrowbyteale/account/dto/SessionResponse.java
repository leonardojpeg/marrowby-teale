package com.marrowbyteale.account.dto;

import java.time.Instant;

/** Answer to registration and login: the Bearer token for {@code Authorization: Bearer <accessToken>}. */
public record SessionResponse(String accessToken, String tokenType, Instant expiresAt, MeResponse me,
        boolean passwordChangeRequired) {

    public static SessionResponse bearer(String accessToken, Instant expiresAt, MeResponse me) {
        return new SessionResponse(accessToken, "Bearer", expiresAt, me, me.mustChangePassword());
    }
}
