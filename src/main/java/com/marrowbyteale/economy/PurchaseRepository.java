package com.marrowbyteale.economy;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    /** Looked up with the caller's id, so someone else's purchase is simply not found (design §4.6). */
    Optional<Purchase> findByIdAndPlayerId(Long id, Long playerId);

    Page<Purchase> findByPlayerIdOrderByCreatedAtDescIdDesc(Long playerId, Pageable pageable);

    /** An offer that has been bought is deactivated instead of deleted, so the history keeps its offer. */
    boolean existsByOfferId(Long offerId);
}
