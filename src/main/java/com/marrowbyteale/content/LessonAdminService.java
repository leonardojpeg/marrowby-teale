package com.marrowbyteale.content;

import com.marrowbyteale.common.GameClock;
import com.marrowbyteale.common.error.ConflictException;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.dto.LessonRequest;
import com.marrowbyteale.content.dto.LessonResponse;
import com.marrowbyteale.learning.LessonProgressRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Admin CRUD for lessons (design §19.2). */
@Service
public class LessonAdminService {

    private final LessonRepository lessons;
    private final ChapterRepository chapters;
    private final ChallengeRepository challenges;
    private final LessonProgressRepository progress;
    private final GameClock clock;

    public LessonAdminService(LessonRepository lessons, ChapterRepository chapters, ChallengeRepository challenges,
            LessonProgressRepository progress, GameClock clock) {
        this.lessons = lessons;
        this.chapters = chapters;
        this.challenges = challenges;
        this.progress = progress;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<LessonResponse> list(Long chapterId) {
        List<Lesson> found = chapterId == null ? lessons.findAllInOrder() : lessons.findByChapterIdOrderByPosition(chapterId);
        return found.stream().map(LessonResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public LessonResponse get(long id) {
        return LessonResponse.of(find(id));
    }

    @Transactional
    public LessonResponse create(LessonRequest request) {
        Chapter chapter = chapter(request.chapterId());
        checkUnique(null, request);
        Lesson lesson = new Lesson(chapter, request.position(), request.slug(), request.title(),
                request.conceptMarkdown(), request.metaDescription(), request.kind(), request.status(), clock.now());
        return LessonResponse.of(lessons.save(lesson));
    }

    @Transactional
    public LessonResponse update(long id, LessonRequest request) {
        Lesson lesson = find(id);
        Chapter chapter = chapter(request.chapterId());
        checkUnique(id, request);
        lesson.update(chapter, request.position(), request.slug(), request.title(), request.conceptMarkdown(),
                request.metaDescription(), request.kind(), request.status(), clock.now());
        return LessonResponse.of(lesson);
    }

    /** Deletes the lesson and its challenges, or archives it if any player has progress in it. */
    @Transactional
    public void delete(long id) {
        Lesson lesson = find(id);
        if (progress.existsByLessonIdIn(List.of(id))) {
            lesson.archive(clock.now());
            return;
        }
        challenges.deleteAll(challenges.findByLessonIdOrderByPosition(id));
        lessons.delete(lesson);
    }

    private Lesson find(long id) {
        return lessons.findById(id).orElseThrow(() -> new NotFoundException("No such lesson."));
    }

    private Chapter chapter(long chapterId) {
        return chapters.findById(chapterId).orElseThrow(() -> new NotFoundException("No such chapter."));
    }

    private void checkUnique(Long selfId, LessonRequest request) {
        lessons.findBySlug(request.slug()).filter(other -> !other.getId().equals(selfId)).ifPresent(other -> {
            throw new ConflictException(ProblemCode.SLUG_TAKEN, "slug", "Another lesson uses this slug.");
        });
        if (request.status() != ContentStatus.ARCHIVED) {
            lessons.findByChapterIdAndPosition(request.chapterId(), request.position())
                    .filter(other -> !other.getId().equals(selfId))
                    .ifPresent(other -> {
                        throw new ConflictException(ProblemCode.POSITION_TAKEN, "position",
                                "Another lesson of this chapter has this position.");
                    });
        }
    }
}
