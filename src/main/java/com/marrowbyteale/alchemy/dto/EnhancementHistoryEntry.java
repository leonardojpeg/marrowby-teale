package com.marrowbyteale.alchemy.dto;

import com.marrowbyteale.alchemy.EnhancementAttempt;
import com.marrowbyteale.alchemy.EnhancementOutcome;
import java.time.Instant;

/** One row of the attempt history (Requirement 20.16): item, start level, materials, chance, outcome and time. */
public record EnhancementHistoryEntry(long id, String itemName, int startLevel, int targetLevel, int coffeeBeansUsed,
        boolean luckyCommitUsed, boolean rubberDuckUsed, int chanceBasisPoints, EnhancementOutcome outcome,
        Instant createdAt) {

    public static EnhancementHistoryEntry of(EnhancementAttempt attempt) {
        return new EnhancementHistoryEntry(attempt.getId(), attempt.getItemName(), attempt.getStartLevel(),
                attempt.getTargetLevel(), attempt.getCoffeeBeansUsed(), attempt.isLuckyCommitUsed(),
                attempt.isRubberDuckUsed(), attempt.getChanceBasisPoints(), attempt.getOutcome(),
                attempt.getCreatedAt());
    }
}
