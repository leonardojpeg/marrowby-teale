package com.marrowbyteale.learning.dto;

import com.marrowbyteale.content.LessonKind;
import com.marrowbyteale.learning.LessonState;
import java.util.List;

/**
 * {@code GET /api/me/roadmap}: the published syllabus in position order with each lesson's state for the caller
 * (design §7.4, reduced to the slice: no building stages, test-out, review or "continue" blocks).
 */
public record RoadmapResponse(List<ChapterEntry> chapters) {

    public record ChapterEntry(long id, String title, String buildingKey, List<LessonEntry> lessons) {
    }

    public record LessonEntry(long id, String slug, String title, LessonKind kind, LessonState state) {
    }
}
