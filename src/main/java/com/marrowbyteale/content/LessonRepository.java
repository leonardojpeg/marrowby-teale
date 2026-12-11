package com.marrowbyteale.content;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByChapterIdOrderByPosition(Long chapterId);

    Optional<Lesson> findBySlug(String slug);

    Optional<Lesson> findByChapterIdAndPosition(Long chapterId, Integer position);

    @Query("select l from Lesson l order by l.chapter.id, case when l.position is null then 1 else 0 end, l.position, l.id")
    List<Lesson> findAllInOrder();
}
