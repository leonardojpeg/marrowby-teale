package com.marrowbyteale.alchemy.dto;

import com.marrowbyteale.alchemy.EnhancementOutcome;
import com.marrowbyteale.player.dto.WalletView;
import com.marrowbyteale.reward.DeskSlot;
import com.marrowbyteale.reward.GlowTier;
import java.time.Instant;
import java.util.List;

/**
 * The result of an attempt (design §12.3), sent only after the transaction committed, so the outcome is final
 * before the page animates it. {@code presentation.fullRollRequired} is true from target +4, where the quick roll is
 * not offered (D132); every timing of the roll is a client value in {@code roll-tuning.js}. Announcements and
 * milestone rewards are Future Work in the slice, so {@code announcementPosted} is false and {@code rewards} empty.
 */
public record EnhancementResult(long attemptId, Item item, EnhancementOutcome outcome, int chanceBasisPoints,
        int failstacksAfter, MaterialsUsed materialsUsed, WalletView wallet, Presentation presentation,
        boolean announcementPosted, List<String> rewards, Instant createdAt) {

    public record Item(Long id, String name, DeskSlot slot, int levelBefore, int levelAfter, GlowTier glowTierBefore,
            GlowTier glowTierAfter, boolean destroyed) {
    }

    public record MaterialsUsed(int coffeeBeans, boolean luckyCommit, boolean rubberDuck) {
    }

    public record Presentation(boolean fullRollRequired) {
    }
}
