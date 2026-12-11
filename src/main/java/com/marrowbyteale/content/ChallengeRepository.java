package com.marrowbyteale.content;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ChallengeRepository extends JpaRepository<Challenge, Long> {

    List<Challenge> findByLessonIdOrderByPosition(Long lessonId);

    Optional<Challenge> findByLessonIdAndPosition(Long lessonId, Integer position);

    @Query("select c from Challenge c order by c.lesson.id, c.position, c.id")
    List<Challenge> findAllInOrder();
}
