package com.marrowbyteale.economy.dto;

import com.marrowbyteale.economy.Material;
import com.marrowbyteale.economy.OfferKind;
import com.marrowbyteale.economy.ShopOffer;

public record ShopOfferAdminView(long id, OfferKind kind, Material material, Long deskItemId, String name,
        int quantity, long price, boolean active, int position) {

    public static ShopOfferAdminView of(ShopOffer offer) {
        Long deskItemId = offer.getDeskItem() == null ? null : offer.getDeskItem().getId();
        return new ShopOfferAdminView(offer.getId(), offer.getKind(), offer.getMaterial(), deskItemId,
                offer.displayName(), offer.getQuantity(), offer.getPrice(), offer.isActive(), offer.getPosition());
    }
}
