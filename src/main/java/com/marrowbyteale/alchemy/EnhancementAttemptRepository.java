package com.marrowbyteale.alchemy;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnhancementAttemptRepository extends JpaRepository<EnhancementAttempt, Long> {

    @EntityGraph(attributePaths = {"item", "item.deskItem"})
    Page<EnhancementAttempt> findByPlayerIdOrderByCreatedAtDescIdDesc(Long playerId, Pageable pageable);

    @EntityGraph(attributePaths = {"item", "item.deskItem"})
    Optional<EnhancementAttempt> findByIdAndPlayerId(Long id, Long playerId);
}
