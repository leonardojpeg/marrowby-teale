package com.marrowbyteale.reward;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnedDeskItemRepository extends JpaRepository<OwnedDeskItem, Long> {

    @EntityGraph(attributePaths = "deskItem")
    List<OwnedDeskItem> findByOwnerIdAndDestroyedAtIsNullOrderById(Long ownerId);
}
