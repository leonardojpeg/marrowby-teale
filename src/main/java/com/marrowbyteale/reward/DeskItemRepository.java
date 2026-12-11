package com.marrowbyteale.reward;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeskItemRepository extends JpaRepository<DeskItem, Long> {

    Optional<DeskItem> findByCode(String code);
}
