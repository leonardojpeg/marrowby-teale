package com.marrowbyteale.player;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PlayerProfileRepository extends JpaRepository<PlayerProfile, Long> {

    /**
     * The profile under {@code SELECT ... FOR UPDATE}: every money-moving service takes this lock first, so one
     * player's purchases and rolls run one after another (design §3.3, §4.6).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PlayerProfile p where p.id = :id")
    Optional<PlayerProfile> findByIdForUpdate(@Param("id") Long id);
}
