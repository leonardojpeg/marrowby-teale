package com.marrowbyteale.economy.dto;

import com.marrowbyteale.economy.Purchase;
import java.time.Instant;

/** One line of the purchase history. */
public record PurchaseView(long id, long offerId, String name, int quantity, long totalPrice, Instant createdAt) {

    public static PurchaseView of(Purchase purchase) {
        return new PurchaseView(purchase.getId(), purchase.getOffer().getId(), purchase.getOffer().displayName(),
                purchase.getQuantity(), purchase.getTotalPrice(), purchase.getCreatedAt());
    }
}
