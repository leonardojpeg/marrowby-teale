package com.marrowbyteale.learning;

import com.marrowbyteale.content.LessonKind;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The unlock rules of design §9.1 as a pure function over the published syllabus and the player's passed lessons.
 * A lesson is completed when passed; in progress when the player has an open run of it; available when it is the
 * first lesson of the first chapter, the previous lesson of its chapter is passed, or it opens a chapter whose
 * previous chapter is passed; otherwise locked. A chapter is passed when its Performance Review is passed (or, for a
 * chapter without one, every lesson). Testing out is Future Work in the slice.
 */
public final class UnlockRules {

    /** A published lesson, as the rules need it. */
    public record LessonRef(long id, LessonKind kind) {
    }

    private UnlockRules() {
    }

    /**
     * @param chapters the published chapters in position order, each with its published lessons in position order
     * @return every lesson's state, in syllabus order
     */
    public static Map<Long, LessonState> states(List<List<LessonRef>> chapters, Set<Long> passed, Set<Long> open) {
        Map<Long, LessonState> states = new LinkedHashMap<>();
        boolean previousChapterPassed = true;
        for (List<LessonRef> lessons : chapters) {
            boolean previousLessonPassed = previousChapterPassed;
            for (LessonRef lesson : lessons) {
                states.put(lesson.id(), state(lesson.id(), previousLessonPassed, passed, open));
                previousLessonPassed = passed.contains(lesson.id());
            }
            previousChapterPassed = chapterPassed(lessons, passed);
        }
        return states;
    }

    static boolean chapterPassed(List<LessonRef> lessons, Set<Long> passed) {
        List<LessonRef> reviews = lessons.stream().filter(l -> l.kind() == LessonKind.PERFORMANCE_REVIEW).toList();
        List<LessonRef> deciding = reviews.isEmpty() ? lessons : reviews;
        return !deciding.isEmpty() && deciding.stream().allMatch(l -> passed.contains(l.id()));
    }

    private static LessonState state(long lessonId, boolean reachable, Set<Long> passed, Set<Long> open) {
        if (passed.contains(lessonId)) {
            return LessonState.COMPLETED;
        }
        if (!reachable) {
            return LessonState.LOCKED;
        }
        return open.contains(lessonId) ? LessonState.IN_PROGRESS : LessonState.AVAILABLE;
    }
}
