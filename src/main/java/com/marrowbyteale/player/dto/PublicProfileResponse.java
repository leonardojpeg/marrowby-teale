package com.marrowbyteale.player.dto;

import com.marrowbyteale.player.CharacterSprite;
import java.time.Instant;

/** What anyone may see of a player (Requirement 22); {@code enhancementRecord} is {@code null} before the first success. */
public record PublicProfileResponse(String username, CharacterSprite sprite, String levelLabel, String titleLine,
        EnhancementRecord enhancementRecord) {

    public record EnhancementRecord(int level, String itemName, Instant reachedAt) {
    }
}
