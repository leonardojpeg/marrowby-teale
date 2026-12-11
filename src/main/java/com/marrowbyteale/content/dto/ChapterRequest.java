package com.marrowbyteale.content.dto;

import com.marrowbyteale.content.ContentStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Admin chapter create/replace (design §7.3 "Admin chapter / lesson"). */
public record ChapterRequest(
        @NotBlank(message = "Required.") @Size(max = 80, message = "1-80 characters.") String title,
        @NotBlank(message = "Required.") @Size(max = 80, message = "At most 80 characters.")
        @Pattern(regexp = SlugRules.PATTERN, message = SlugRules.MESSAGE) String slug,
        @NotBlank(message = "Required.") @Size(max = 20_000, message = "1-20000 characters.") String summary,
        @NotBlank(message = "Required.") String buildingKey,
        @NotNull(message = "Required.") @Min(value = 1, message = "At least 1.") Integer position,
        @NotNull(message = "Required.") ContentStatus status) {

    public ChapterRequest {
        title = strip(title);
        slug = strip(slug);
        summary = strip(summary);
        buildingKey = strip(buildingKey);
    }

    static String strip(String value) {
        return value == null ? null : value.strip();
    }
}
