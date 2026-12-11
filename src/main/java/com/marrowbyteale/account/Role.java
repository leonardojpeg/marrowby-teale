package com.marrowbyteale.account;

/** The two roles of Requirement 3; Spring Security sees them as {@code ROLE_PLAYER} and {@code ROLE_ADMIN}. */
public enum Role {
    PLAYER,
    ADMIN;

    public String authority() {
        return "ROLE_" + name();
    }
}
