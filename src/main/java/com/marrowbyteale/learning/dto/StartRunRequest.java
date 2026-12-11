package com.marrowbyteale.learning.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** {@code POST /api/me/runs} (design §7.3 "Start run"; the slice has no test-out, so there is no {@code mode}). */
public record StartRunRequest(@NotNull(message = "Required.") @Positive(message = "Must be a positive id.") Long lessonId) {
}
