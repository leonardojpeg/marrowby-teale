package com.marrowbyteale.common.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** {@code marrowbyteale.economy.*}: the balance numbers that are configuration rather than code (design §22). */
@Validated
@ConfigurationProperties("marrowbyteale.economy")
public record EconomyProperties(@Min(0) @Max(100_000) long registrationStoryPoints,
        @Min(0) @Max(10_000) long lessonPassStoryPoints,
        @Min(0) @Max(100) int lessonPassCoffeeBeans,
        @Min(0) @Max(100) int lessonPassBonusCoffeeBeans,
        @Min(0) @Max(1_000) long scenarioFirstAnswerStoryPoints,
        @Min(0) @Max(1_000) long storyPointsPerLevelReached) {
}
