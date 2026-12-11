package com.marrowbyteale.alchemy;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * One row of the alchemy table: the chance of reaching {@code target} before failstacks and a Lucky Commit, in basis
 * points (1/100 of a percent), the Coffee Beans one attempt costs, and what a failure does.
 */
public record AlchemyLevel(
        @Min(1) @Max(15) int target,
        @Min(1) @Max(9_900) int baseChanceBasisPoints,
        @Min(1) int coffeeBeans,
        @NotNull FailureBand failureBand) {
}
