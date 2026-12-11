package com.marrowbyteale.progression;

import com.marrowbyteale.content.ScenarioTier;

/**
 * XP per answer (design §10.1, §22.2). Base 10 / 20 / 30 by difficulty; ×1.5 on the first ever attempt when neither
 * the hint nor the mentor was used; ×0.25 on a replay or under the repeat rule, rounded half up and at least 1, and
 * never stacked. A workplace scenario pays its option's tier instead: BEST 10, GOOD 7, POOR 3. The daily cap on
 * reduced-rate XP (Q23) is Future Work in the slice.
 */
public final class XpCalculator {

    private XpCalculator() {
    }

    /**
     * XP for a correct answer to a gradable challenge.
     *
     * @param reducedRate the ×0.25 factor applies: the lesson was passed before this run (replay) or the player
     *                    already answered this challenge correctly in an earlier run (repeat rule)
     */
    public static int forCorrectAnswer(int difficulty, boolean firstTry, boolean hintUsed, boolean mentorUsed,
            boolean reducedRate) {
        int base = base(difficulty);
        int xp = firstTry && !hintUsed && !mentorUsed ? base * 3 / 2 : base;
        return reducedRate ? quarter(xp) : xp;
    }

    /** XP for any workplace scenario choice: every option earns, by its tier (no option is simply wrong, D20). */
    public static int forScenario(ScenarioTier tier, boolean reducedRate) {
        int xp = switch (tier) {
            case BEST -> 10;
            case GOOD -> 7;
            case POOR -> 3;
        };
        return reducedRate ? quarter(xp) : xp;
    }

    /** {@code xp × 0.25} rounded half up, at least 1: 3 → 1, 7 → 2, 10 → 3, 45 → 11. */
    public static int quarter(int xp) {
        return Math.max(1, (xp + 2) / 4);
    }

    private static int base(int difficulty) {
        if (difficulty < 1 || difficulty > 3) {
            throw new IllegalArgumentException("Difficulty must be 1-3: " + difficulty);
        }
        return 10 * difficulty;
    }
}
