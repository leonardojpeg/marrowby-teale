package com.marrowbyteale.content;

import com.marrowbyteale.common.error.ConflictException;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.dto.ChapterRequest;
import com.marrowbyteale.content.dto.ChapterResponse;
import com.marrowbyteale.learning.LessonProgressRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Admin CRUD for chapters (design §19.2): uniqueness pre-checks give clean 409s, the indexes are the backstop. */
@Service
public class ChapterAdminService {

    private final ChapterRepository chapters;
    private final LessonRepository lessons;
    private final ChallengeRepository challenges;
    private final LessonProgressRepository progress;
    private final ContentValidator validator;

    public ChapterAdminService(ChapterRepository chapters, LessonRepository lessons, ChallengeRepository challenges,
            LessonProgressRepository progress, ContentValidator validator) {
        this.chapters = chapters;
        this.lessons = lessons;
        this.challenges = challenges;
        this.progress = progress;
        this.validator = validator;
    }

    @Transactional(readOnly = true)
    public List<ChapterResponse> list() {
        return chapters.findAllInOrder().stream().map(ChapterResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public ChapterResponse get(long id) {
        return ChapterResponse.of(find(id));
    }

    @Transactional
    public ChapterResponse create(ChapterRequest request) {
        validator.validateChapter(request);
        checkUnique(null, request);
        Chapter chapter = new Chapter(request.position(), request.slug(), request.title(), request.summary(),
                request.buildingKey(), request.status());
        return ChapterResponse.of(chapters.save(chapter));
    }

    @Transactional
    public ChapterResponse update(long id, ChapterRequest request) {
        Chapter chapter = find(id);
        validator.validateChapter(request);
        checkUnique(id, request);
        chapter.update(request.position(), request.slug(), request.title(), request.summary(), request.buildingKey(),
                request.status());
        return ChapterResponse.of(chapter);
    }

    /** Deletes the chapter with its lessons and challenges, or archives it if any player has progress in it. */
    @Transactional
    public void delete(long id) {
        Chapter chapter = find(id);
        List<Lesson> chapterLessons = lessons.findByChapterIdOrderByPosition(id);
        List<Long> lessonIds = chapterLessons.stream().map(Lesson::getId).toList();
        if (!lessonIds.isEmpty() && progress.existsByLessonIdIn(lessonIds)) {
            chapter.archive();
            return;
        }
        for (Lesson lesson : chapterLessons) {
            challenges.deleteAll(challenges.findByLessonIdOrderByPosition(lesson.getId()));
        }
        lessons.deleteAll(chapterLessons);
        chapters.delete(chapter);
    }

    private Chapter find(long id) {
        return chapters.findById(id).orElseThrow(() -> new NotFoundException("No such chapter."));
    }

    private void checkUnique(Long selfId, ChapterRequest request) {
        chapters.findBySlug(request.slug()).filter(other -> !other.getId().equals(selfId)).ifPresent(other -> {
            throw new ConflictException(ProblemCode.SLUG_TAKEN, "slug", "Another chapter uses this slug.");
        });
        if (request.status() != ContentStatus.ARCHIVED) {
            chapters.findByPosition(request.position()).filter(other -> !other.getId().equals(selfId))
                    .ifPresent(other -> {
                        throw new ConflictException(ProblemCode.POSITION_TAKEN, "position",
                                "Another chapter has this position.");
                    });
        }
        if (request.status() == ContentStatus.PUBLISHED) {
            boolean taken = chapters.findByBuildingKeyAndStatus(request.buildingKey(), ContentStatus.PUBLISHED)
                    .stream().anyMatch(other -> !other.getId().equals(selfId));
            if (taken) {
                throw new ConflictException(ProblemCode.BUILDING_TAKEN, "buildingKey",
                        "Another published chapter uses this building.");
            }
        }
    }
}
