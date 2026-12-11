package com.marrowbyteale.player;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Standing with the three departments (Requirement 27), changed by workplace scenario choices. */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reputation {

    @Column(name = "reputation_security", nullable = false)
    private int security;

    @Column(name = "reputation_operations", nullable = false)
    private int operations;

    @Column(name = "reputation_management", nullable = false)
    private int management;

    static Reputation neutral() {
        return new Reputation();
    }

    /** Applies a workplace scenario choice's effect on the three departments (Requirement 6.10). */
    public void apply(int securityDelta, int operationsDelta, int managementDelta) {
        security = Math.addExact(security, securityDelta);
        operations = Math.addExact(operations, operationsDelta);
        management = Math.addExact(management, managementDelta);
    }
}
