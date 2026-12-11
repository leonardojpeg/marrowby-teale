package com.marrowbyteale.content;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    Optional<Chapter> findBySlug(String slug);

    Optional<Chapter> findByPosition(Integer position);

    List<Chapter> findByBuildingKeyAndStatus(String buildingKey, ContentStatus status);

    /** Placed chapters by position, archived ones (no position) last. */
    @Query("select c from Chapter c order by case when c.position is null then 1 else 0 end, c.position, c.id")
    List<Chapter> findAllInOrder();
}
