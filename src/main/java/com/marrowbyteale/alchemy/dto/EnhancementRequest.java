package com.marrowbyteale.alchemy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * {@code POST /api/me/enhancements} (design §7.3 "Enhancement"). {@code expectedChanceBasisPoints} is the chance
 * the page showed; the server refuses the attempt with {@code 409 CHANCE_CHANGED} if it is no longer the chance.
 */
public record EnhancementRequest(
        @NotNull(message = "Required.") @Positive(message = "Must be a positive id.") Long ownedItemId,
        Boolean useLuckyCommit,
        Boolean useRubberDuck,
        @NotNull(message = "Required.") @Min(value = 0, message = "0-10000.") @Max(value = 10_000, message = "0-10000.")
        Integer expectedChanceBasisPoints) {

    public boolean luckyCommit() {
        return Boolean.TRUE.equals(useLuckyCommit);
    }

    public boolean rubberDuck() {
        return Boolean.TRUE.equals(useRubberDuck);
    }
}
