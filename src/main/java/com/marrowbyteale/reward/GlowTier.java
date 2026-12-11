package com.marrowbyteale.reward;

/** The glow an enhanced item shows (design §10.7, D116): from +7, +10, +13 and +15. */
public enum GlowTier {
    NONE,
    TIER_1,
    TIER_2,
    TIER_3,
    TIER_4;

    public static GlowTier forLevel(int enhancementLevel) {
        if (enhancementLevel < 0 || enhancementLevel > 15) {
            throw new IllegalArgumentException("Enhancement levels run from 0 to 15: " + enhancementLevel);
        }
        if (enhancementLevel == 15) {
            return TIER_4;
        }
        if (enhancementLevel >= 13) {
            return TIER_3;
        }
        if (enhancementLevel >= 10) {
            return TIER_2;
        }
        return enhancementLevel >= 7 ? TIER_1 : NONE;
    }
}
