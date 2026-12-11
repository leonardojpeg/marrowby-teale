package com.marrowbyteale.content;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * The syllabus seed loads all approved content into the test database at the first start, and a second run adds
 * nothing. Other integration tests add their own chapters, so the counts are taken over the seeded chapters only.
 */
@SpringBootTest
@ActiveProfiles("test")
class SeedingIT {

    private static final List<String> SEEDED_CHAPTERS = List.of("java-fundamentals", "object-oriented-programming",
            "collections-and-streams");

    @Autowired
    private ChapterRepository chapters;

    @Autowired
    private LessonRepository lessons;

    @Autowired
    private ChallengeRepository challenges;

    @Autowired
    private SyllabusSeeder seeder;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private int[] seededCounts() {
        int[] counts = new int[3];
        for (String slug : SEEDED_CHAPTERS) {
            Chapter chapter = chapters.findBySlug(slug).orElseThrow();
            assertThat(chapter.getStatus()).isEqualTo(ContentStatus.PUBLISHED);
            counts[0]++;
            for (Lesson lesson : lessons.findByChapterIdOrderByPosition(chapter.getId())) {
                counts[1]++;
                counts[2] += challenges.findByLessonIdOrderByPosition(lesson.getId()).size();
            }
        }
        return counts;
    }

    @Test
    void allApprovedContentIsSeeded() {
        assertThat(seededCounts()).containsExactly(3, 20, 140);
        Chapter first = chapters.findBySlug("java-fundamentals").orElseThrow();
        assertThat(first.getPosition()).isEqualTo(1);
        assertThat(first.getBuildingKey()).isEqualTo("annex");
        Lesson review = lessons.findBySlug("chapter-1-performance-review").orElseThrow();
        assertThat(review.getKind()).isEqualTo(LessonKind.PERFORMANCE_REVIEW);
        assertThat(review.getPosition()).isEqualTo(7);
    }

    @Test
    void aSecondRunAddsNothing() {
        long chaptersBefore = chapters.count();
        long challengesBefore = challenges.count();

        transactionTemplate.executeWithoutResult(status -> seeder.run());

        assertThat(chapters.count()).isEqualTo(chaptersBefore);
        assertThat(challenges.count()).isEqualTo(challengesBefore);
        assertThat(seededCounts()).containsExactly(3, 20, 140);
    }
}
