package com.marrowbyteale.learning.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * {@code POST /api/me/runs/{runId}/answers} (design §7.3 "Run answer" and "Answer shape"). {@code answer} carries
 * exactly the fields of the current challenge's type; any other combination is a 400 {@code ANSWER_SHAPE_MISMATCH}.
 */
public record AnswerRequest(
        @NotNull(message = "Required.") @Positive(message = "Must be a positive id.") Long challengeId,
        @NotNull(message = "Required.") @Min(value = 0, message = "At least 0.") Integer contentVersion,
        @NotNull(message = "Required.") @Valid Payload answer) {

    /** {@code {optionId}}, {@code {text}}, {@code {lineNumber, fixOptionId}} or {@code {lineKeys}}. */
    public record Payload(
            @Min(value = 0, message = "At least 0.") @Max(value = 99, message = "At most 99.") Integer optionId,
            @Size(max = 2_000, message = "At most 2000 characters.") String text,
            @Min(value = 1, message = "At least 1.") @Max(value = 999, message = "At most 999.") Integer lineNumber,
            @Min(value = 0, message = "At least 0.") @Max(value = 99, message = "At most 99.") Integer fixOptionId,
            @Size(max = 50, message = "At most 50 lines.")
            List<@NotNull(message = "Required.") @Size(min = 1, max = 8, message = "1-8 characters.") String> lineKeys) {
    }
}
