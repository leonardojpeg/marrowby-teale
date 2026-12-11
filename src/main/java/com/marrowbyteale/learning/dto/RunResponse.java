package com.marrowbyteale.learning.dto;

import com.marrowbyteale.content.dto.ChallengeView;
import com.marrowbyteale.learning.RunMode;
import com.marrowbyteale.learning.RunStatus;

/**
 * A run's state and its current challenge (design §7.4 {@code RunResponse}); {@code current} is {@code null} once
 * every challenge is answered, and then {@code scorePercent} and {@code passed} are set.
 */
public record RunResponse(long id, long lessonId, String lessonTitle, RunMode mode, RunStatus status, int answered,
        int total, Integer scorePercent, Boolean passed, ChallengeView current) {
}
