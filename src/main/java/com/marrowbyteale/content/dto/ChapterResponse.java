package com.marrowbyteale.content.dto;

import com.marrowbyteale.content.Chapter;
import com.marrowbyteale.content.ContentStatus;

public record ChapterResponse(long id, Integer position, String slug, String title, String summary,
        String buildingKey, ContentStatus status) {

    public static ChapterResponse of(Chapter chapter) {
        return new ChapterResponse(chapter.getId(), chapter.getPosition(), chapter.getSlug(), chapter.getTitle(),
                chapter.getSummary(), chapter.getBuildingKey(), chapter.getStatus());
    }
}
