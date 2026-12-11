package com.marrowbyteale.learning;

/** A lesson's state for one player, derived on every read (design §9.1), never stored. */
public enum LessonState {
    LOCKED,
    AVAILABLE,
    IN_PROGRESS,
    COMPLETED
}
