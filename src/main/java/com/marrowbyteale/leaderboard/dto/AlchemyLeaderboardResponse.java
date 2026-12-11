package com.marrowbyteale.leaderboard.dto;

import java.util.List;

/**
 * {@code GET /api/leaderboards/alchemy} (design §7.4, §14.1): the top 50 and the caller's own rank, or {@code null}
 * when the caller has no item above +0 (or is an admin). Entries show the player display only, never an email.
 */
public record AlchemyLeaderboardResponse(List<Entry> entries, Me me) {

    public record Entry(int rank, PlayerDisplay display, String itemName, int level) {
    }

    /** Username and level, linking to the public profile (Requirement 21.3, 22.2). */
    public record PlayerDisplay(String username, String levelLabel) {
    }

    public record Me(int rank, int level) {
    }
}
