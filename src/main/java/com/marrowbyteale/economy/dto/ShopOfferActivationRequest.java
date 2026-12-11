package com.marrowbyteale.economy.dto;

import jakarta.validation.constraints.NotNull;

/** {@code PATCH /api/admin/shop-offers/{id}}: switch an offer on or off. */
public record ShopOfferActivationRequest(@NotNull(message = "Required.") Boolean active) {
}
