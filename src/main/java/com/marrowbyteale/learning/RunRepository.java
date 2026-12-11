package com.marrowbyteale.learning;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RunRepository extends JpaRepository<Run, Long> {

    /** Someone else's run is not found, so the answer is the same 404 as for an unknown id. */
    Optional<Run> findByIdAndPlayerId(Long id, Long playerId);

    /** The run under {@code SELECT ... FOR UPDATE}: the first lock of the answer path (design §3.3, §9.5 step 1). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Run r where r.id = :id and r.player.id = :playerId")
    Optional<Run> findByIdAndPlayerIdForUpdate(@Param("id") Long id, @Param("playerId") Long playerId);

    Optional<Run> findFirstByPlayerIdAndLessonIdAndStatusOrderByIdDesc(Long playerId, Long lessonId, RunStatus status);

    @Query("select r.lesson.id from Run r where r.player.id = :playerId and r.status = :status")
    List<Long> findLessonIdsByPlayerIdAndStatus(@Param("playerId") Long playerId, @Param("status") RunStatus status);
}
