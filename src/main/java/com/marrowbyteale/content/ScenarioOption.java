package com.marrowbyteale.content;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** One choice of a workplace scenario, with its tier and its effect on the three departments (Requirement 27). */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ScenarioOption {

    @Column(nullable = false, length = 300)
    private String text;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 8)
    private ScenarioTier tier;

    @Column(name = "security_delta", nullable = false)
    private int securityDelta;

    @Column(name = "operations_delta", nullable = false)
    private int operationsDelta;

    @Column(name = "management_delta", nullable = false)
    private int managementDelta;

    public ScenarioOption(String text, ScenarioTier tier, int securityDelta, int operationsDelta,
            int managementDelta) {
        this.text = text;
        this.tier = tier;
        this.securityDelta = securityDelta;
        this.operationsDelta = operationsDelta;
        this.managementDelta = managementDelta;
    }
}
