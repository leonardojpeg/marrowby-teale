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

    /** The bounds of each department's standing (design §10.6). */
    public static final int MIN = -100;
    public static final int MAX = 100;

    /**
     * Applies a workplace scenario choice's effect on the three departments (Requirement 6.10), each clamped to
     * {@value #MIN}…{@value #MAX} (design §10.6).
     */
    public void apply(int securityDelta, int operationsDelta, int managementDelta) {
        security = clamp(security, securityDelta);
        operations = clamp(operations, operationsDelta);
        management = clamp(management, managementDelta);
    }

    private static int clamp(int value, int delta) {
        return Math.clamp((long) value + delta, MIN, MAX);
    }
}
