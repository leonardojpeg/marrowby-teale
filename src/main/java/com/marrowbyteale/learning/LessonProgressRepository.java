package com.marrowbyteale.learning;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    /** Whether any player has progress in these lessons; such content is archived instead of deleted (§19.2). */
    boolean existsByLessonIdIn(Collection<Long> lessonIds);

    Optional<LessonProgress> findByPlayerIdAndLessonId(Long playerId, Long lessonId);

    @Query("select p.lesson.id from LessonProgress p where p.player.id = :playerId and p.passed = true")
    List<Long> findPassedLessonIds(@Param("playerId") Long playerId);
}
