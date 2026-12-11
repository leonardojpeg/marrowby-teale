package com.marrowbyteale.alchemy;

/** What an attempt did to the item (design §12.2 step 9). */
public enum EnhancementOutcome {
    SUCCESS,
    /** Failure toward +1 to +3: the level stays. */
    FAILED_KEPT,
    /** Failure toward +4 to +9: back to +0. */
    FAILED_RESET,
    /** Failure toward +4 or higher with a Rubber Duck: the level stays and the duck is spent. */
    SAVED_BY_DUCK,
    /** Failure toward +10 to +15: the item is destroyed. */
    DESTROYED;

    /** The outcome of a failure in {@code band}, with or without a Rubber Duck in its slot. */
    public static EnhancementOutcome failure(FailureBand band, boolean rubberDuck) {
        return switch (band) {
            case KEPT -> FAILED_KEPT;
            case RESET -> rubberDuck ? SAVED_BY_DUCK : FAILED_RESET;
            case DESTROYED -> rubberDuck ? SAVED_BY_DUCK : DESTROYED;
        };
    }

    /** The item's level after the attempt; a destroyed item keeps the level it had when it shattered. */
    public int levelAfter(int startLevel) {
        return switch (this) {
            case SUCCESS -> startLevel + 1;
            case FAILED_RESET -> 0;
            case FAILED_KEPT, SAVED_BY_DUCK, DESTROYED -> startLevel;
        };
    }
}
