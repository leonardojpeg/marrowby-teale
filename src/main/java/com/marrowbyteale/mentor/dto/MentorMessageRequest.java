package com.marrowbyteale.mentor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /api/me/mentor/conversations/{lessonId}/messages} (design §17.2). {@code challengeId} names the
 * current challenge of the player's open run of that lesson; without it the question is about the lesson itself.
 */
public record MentorMessageRequest(
        @Positive(message = "Must be a positive id.") Long challengeId,
        @NotBlank(message = "Required.") @Size(max = 500, message = "At most 500 characters.") String text) {
}
