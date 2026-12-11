package com.marrowbyteale.learning;

import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    /** Whether any player has progress in these lessons; such content is archived instead of deleted (§19.2). */
    boolean existsByLessonIdIn(Collection<Long> lessonIds);
}
