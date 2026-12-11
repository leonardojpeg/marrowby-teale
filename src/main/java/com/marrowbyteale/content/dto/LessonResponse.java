package com.marrowbyteale.content.dto;

import com.marrowbyteale.content.ContentStatus;
import com.marrowbyteale.content.Lesson;
import com.marrowbyteale.content.LessonKind;
import java.time.Instant;

public record LessonResponse(long id, long chapterId, Integer position, String slug, String title,
        String conceptMarkdown, String metaDescription, LessonKind kind, ContentStatus status, Instant updatedAt) {

    public static LessonResponse of(Lesson lesson) {
        return new LessonResponse(lesson.getId(), lesson.getChapter().getId(), lesson.getPosition(), lesson.getSlug(),
                lesson.getTitle(), lesson.getConceptMarkdown(), lesson.getMetaDescription(), lesson.getKind(),
                lesson.getStatus(), lesson.getUpdatedAt());
    }
}
