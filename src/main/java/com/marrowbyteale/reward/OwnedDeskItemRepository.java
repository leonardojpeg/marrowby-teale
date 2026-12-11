package com.marrowbyteale.reward;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OwnedDeskItemRepository extends JpaRepository<OwnedDeskItem, Long> {

    @EntityGraph(attributePaths = "deskItem")
    List<OwnedDeskItem> findByOwnerIdAndDestroyedAtIsNullOrderById(Long ownerId);

    /** Someone else's item and a destroyed one are not found: the same 404 (design §12.2 step 2). */
    @EntityGraph(attributePaths = "deskItem")
    Optional<OwnedDeskItem> findByIdAndOwnerIdAndDestroyedAtIsNull(Long id, Long ownerId);

    /** The item under {@code SELECT ... FOR UPDATE}, taken after the profile lock (§3.3). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from OwnedDeskItem i join fetch i.deskItem where i.id = :id and i.owner.id = :ownerId"
            + " and i.destroyedAt is null")
    Optional<OwnedDeskItem> findByIdAndOwnerIdForUpdate(@Param("id") Long id, @Param("ownerId") Long ownerId);
}
