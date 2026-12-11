package com.marrowbyteale.content.dto;

import com.marrowbyteale.content.ContentStatus;
import com.marrowbyteale.content.LessonKind;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Admin lesson create/replace (design §7.3 "Admin chapter / lesson"). */
public record LessonRequest(
        @NotNull(message = "Required.") @Positive(message = "Must be a positive id.") Long chapterId,
        @NotBlank(message = "Required.") @Size(max = 80, message = "1-80 characters.") String title,
        @NotBlank(message = "Required.") @Size(max = 80, message = "At most 80 characters.")
        @Pattern(regexp = SlugRules.PATTERN, message = SlugRules.MESSAGE) String slug,
        @NotBlank(message = "Required.") @Size(max = 20_000, message = "1-20000 characters.") String conceptMarkdown,
        @NotNull(message = "Required.") @Size(min = 50, max = 160, message = "50-160 characters.") String metaDescription,
        @NotNull(message = "Required.") @Min(value = 1, message = "At least 1.") Integer position,
        @NotNull(message = "Required.") LessonKind kind,
        @NotNull(message = "Required.") ContentStatus status) {

    public LessonRequest {
        title = ChapterRequest.strip(title);
        slug = ChapterRequest.strip(slug);
        conceptMarkdown = ChapterRequest.strip(conceptMarkdown);
        metaDescription = ChapterRequest.strip(metaDescription);
    }
}
