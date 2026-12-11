package com.marrowbyteale.alchemy.dto;

import com.marrowbyteale.alchemy.FailureBand;

/**
 * {@code GET /api/me/enhancement-quote} (design §7.4): what the next attempt on this item would cost and its exact
 * chance in basis points, with the breakdown the alchemy box shows (base, failstacks, Lucky Commit; §13.1). The
 * breakdown parts are each truncated, so their sum can differ from the chance by a basis point or hit the 99% cap.
 */
public record QuoteResponse(long ownedItemId, String itemName, int currentLevel, int targetLevel,
        int chanceBasisPoints, Breakdown breakdown, int coffeeBeans, FailureBand failureBand, int failstacks,
        boolean affordable, boolean fullRollRequired) {

    public record Breakdown(int baseBasisPoints, int failstackBasisPoints, int luckyCommitBasisPoints) {
    }
}
