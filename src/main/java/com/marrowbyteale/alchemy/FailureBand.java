package com.marrowbyteale.alchemy;

/** What a failed attempt does to the item without a Rubber Duck (design §12.2 step 9, §22.2). */
public enum FailureBand {
    /** Toward +1 to +3: the item keeps its level. */
    KEPT,
    /** Toward +4 to +9: the item falls back to +0. */
    RESET,
    /** Toward +10 to +15: the item is destroyed. */
    DESTROYED;

    /** The band the design fixes for a target level; the configuration must agree with it. */
    public static FailureBand forTarget(int targetLevel) {
        if (targetLevel <= 3) {
            return KEPT;
        }
        return targetLevel <= 9 ? RESET : DESTROYED;
    }
}
