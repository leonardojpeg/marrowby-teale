package com.marrowbyteale.learning;

import java.util.Random;
import org.springframework.stereotype.Component;

/**
 * The display order of a challenge's options and lines (design §9.3): a Fisher–Yates shuffle driven by a
 * {@link Random} seeded with {@code seed ^ (challengeId × 0x9E3779B97F4A7C15L) ^ salt}. {@code java.util.Random}'s
 * algorithm is fixed by its Javadoc, so the same seed gives the same order on every JVM and after a restart, and the
 * answer path can map a displayed position back to the stored index without storing the order.
 */
@Component
public class ShuffleService {

    public static final long OPTIONS = 0x4F50_5449_4F4E_5331L;
    public static final long FIX_OPTIONS = 0x4649_584F_5054_5332L;
    public static final long LINES = 0x4C49_4E45_5300_0033L;

    private static final long GOLDEN_GAMMA = 0x9E3779B97F4A7C15L;

    /** {@code result[displayedPosition]} is the stored index shown at that position. */
    public int[] permutation(long seed, long challengeId, long salt, int n) {
        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        Random random = new Random(seed ^ (challengeId * GOLDEN_GAMMA) ^ salt);
        for (int i = n - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int swap = order[i];
            order[i] = order[j];
            order[j] = swap;
        }
        return order;
    }

    /** The displayed position of a stored index: the inverse of {@link #permutation}. */
    public int displayedPosition(int[] permutation, int storedIndex) {
        for (int position = 0; position < permutation.length; position++) {
            if (permutation[position] == storedIndex) {
                return position;
            }
        }
        throw new IllegalArgumentException("No such stored index: " + storedIndex);
    }
}
