package com.marrowbyteale.security;

import java.io.Serializable;
import java.security.Principal;

/** The authenticated caller as controllers see it: only the user id, so {@code getName()} is the id. */
public record MarrowbyTealePrincipal(long userId) implements Principal, Serializable {

    @Override
    public String getName() {
        return Long.toString(userId);
    }
}
