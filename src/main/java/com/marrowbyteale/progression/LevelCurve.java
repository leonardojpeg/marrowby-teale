package com.marrowbyteale.progression;

import java.util.Arrays;
import java.util.List;

/**
 * The 35-level curve of design §10.2 and §22.2: going from level n to n + 1 costs {@code (n + 9)²} XP, so the cost
 * rises every level (Requirement 7.4), and the thresholds run from 0 XP at level 1 to 27 149 XP at level 35. Total
 * XP keeps counting after level 35. Titles come in bands of five levels.
 */
public final class LevelCurve {

    public static final int MAX_LEVEL = 35;

    private static final List<String> TITLES = List.of("Intern", "Junior Developer", "Developer",
            "Senior Developer", "Tech Lead", "Staff Engineer", "Principal Engineer");

    /** {@code THRESHOLDS[n - 1]} is the total XP needed to reach level n. */
    private static final long[] THRESHOLDS = new long[MAX_LEVEL];

    static {
        for (int level = 2; level <= MAX_LEVEL; level++) {
            THRESHOLDS[level - 1] = THRESHOLDS[level - 2] + costToNext(level - 1);
        }
    }

    private LevelCurve() {
    }

    /** XP needed to go from {@code level} to {@code level + 1}. */
    public static long costToNext(int level) {
        if (level < 1 || level >= MAX_LEVEL) {
            throw new IllegalArgumentException("Level must be 1-" + (MAX_LEVEL - 1) + ": " + level);
        }
        long n = level;
        return (n + 9) * (n + 9);
    }

    /** Total XP at which {@code level} is reached. */
    public static long threshold(int level) {
        requireLevel(level);
        return THRESHOLDS[level - 1];
    }

    /** The level a player with {@code totalXp} has reached: a binary search over the thresholds. */
    public static int levelFor(long totalXp) {
        if (totalXp < 0) {
            throw new IllegalArgumentException("Total XP cannot be negative: " + totalXp);
        }
        int index = Arrays.binarySearch(THRESHOLDS, totalXp);
        return index >= 0 ? index + 1 : -index - 1;
    }

    /** The title band of {@code level}: Intern for 1–5, Junior Developer for 6–10 … Principal Engineer for 31–35. */
    public static String titleFor(int level) {
        requireLevel(level);
        return TITLES.get((level - 1) / 5);
    }

    private static void requireLevel(int level) {
        if (level < 1 || level > MAX_LEVEL) {
            throw new IllegalArgumentException("Level must be 1-" + MAX_LEVEL + ": " + level);
        }
    }
}
