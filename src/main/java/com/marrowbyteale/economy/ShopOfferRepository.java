package com.marrowbyteale.economy;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopOfferRepository extends JpaRepository<ShopOffer, Long> {

    List<ShopOffer> findByActiveTrueOrderByPositionAscIdAsc();

    List<ShopOffer> findAllByOrderByPositionAscIdAsc();
}
