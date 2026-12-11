package com.marrowbyteale.economy.dto;

import com.marrowbyteale.economy.Material;
import com.marrowbyteale.economy.OfferKind;
import com.marrowbyteale.economy.ShopOffer;

/** An active offer as players see it; {@code material} is {@code null} for desk items. */
public record ShopOfferView(long id, OfferKind kind, String name, Material material, int quantity, long price) {

    public static ShopOfferView of(ShopOffer offer) {
        return new ShopOfferView(offer.getId(), offer.getKind(), offer.displayName(), offer.getMaterial(),
                offer.getQuantity(), offer.getPrice());
    }
}
