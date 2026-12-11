package com.marrowbyteale.learning;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RunItemRepository extends JpaRepository<RunItem, Long> {

    @EntityGraph(attributePaths = "challenge")
    List<RunItem> findByRunIdOrderByPosition(Long runId);

    boolean existsByChallengeId(Long challengeId);
}
