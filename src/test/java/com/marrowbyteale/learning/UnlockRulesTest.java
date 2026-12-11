package com.marrowbyteale.learning;

import static org.assertj.core.api.Assertions.assertThat;

import com.marrowbyteale.content.LessonKind;
import com.marrowbyteale.learning.UnlockRules.LessonRef;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** The unlock rules of design §9.1 over a two-chapter syllabus. */
class UnlockRulesTest {

    private static final List<List<LessonRef>> SYLLABUS = List.of(
            List.of(new LessonRef(1, LessonKind.REGULAR), new LessonRef(2, LessonKind.REGULAR),
                    new LessonRef(3, LessonKind.PERFORMANCE_REVIEW)),
            List.of(new LessonRef(4, LessonKind.REGULAR), new LessonRef(5, LessonKind.PERFORMANCE_REVIEW)));

    @Test
    void aNewPlayerSeesOnlyTheFirstLessonAvailable() {
        Map<Long, LessonState> states = UnlockRules.states(SYLLABUS, Set.of(), Set.of());
        assertThat(states).containsExactly(Map.entry(1L, LessonState.AVAILABLE), Map.entry(2L, LessonState.LOCKED),
                Map.entry(3L, LessonState.LOCKED), Map.entry(4L, LessonState.LOCKED),
                Map.entry(5L, LessonState.LOCKED));
    }

    @Test
    void passingALessonOpensTheNextOneOfItsChapter() {
        Map<Long, LessonState> states = UnlockRules.states(SYLLABUS, Set.of(1L), Set.of());
        assertThat(states.get(1L)).isEqualTo(LessonState.COMPLETED);
        assertThat(states.get(2L)).isEqualTo(LessonState.AVAILABLE);
        assertThat(states.get(3L)).isEqualTo(LessonState.LOCKED);
    }

    @Test
    void anOpenRunIsInProgress() {
        assertThat(UnlockRules.states(SYLLABUS, Set.of(1L), Set.of(2L)).get(2L)).isEqualTo(LessonState.IN_PROGRESS);
    }

    @Test
    void theNextChapterOpensOnlyWithThePerformanceReview() {
        assertThat(UnlockRules.states(SYLLABUS, Set.of(1L, 2L), Set.of()).get(4L)).isEqualTo(LessonState.LOCKED);
        Map<Long, LessonState> states = UnlockRules.states(SYLLABUS, Set.of(1L, 2L, 3L), Set.of());
        assertThat(states.get(4L)).isEqualTo(LessonState.AVAILABLE);
        assertThat(states.get(5L)).isEqualTo(LessonState.LOCKED);
    }

    @Test
    void passedLessonsStayCompletedForReplays() {
        Map<Long, LessonState> states = UnlockRules.states(SYLLABUS, Set.of(1L, 2L, 3L, 4L, 5L), Set.of());
        assertThat(states.values()).containsOnly(LessonState.COMPLETED);
    }
}
