package com.marrowbyteale.account.dto;

import com.marrowbyteale.account.Role;
import com.marrowbyteale.player.CharacterSprite;
import com.marrowbyteale.player.OnboardingStep;
import com.marrowbyteale.player.Placement;
import com.marrowbyteale.player.dto.WalletView;
import com.marrowbyteale.progression.DailyGoal;

/** The caller's own account; {@code player} is {@code null} for an admin, who has no game state. */
public record MeResponse(long id, String username, String email, Role role, boolean mustChangePassword,
        PlayerBlock player) {

    public record PlayerBlock(CharacterSprite sprite, int level, long totalXp, DailyGoal dailyGoal,
            Placement placement, OnboardingStep onboardingStep, boolean alchemyUnlocked, WalletView wallet) {
    }
}
