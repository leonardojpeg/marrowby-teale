package com.marrowbyteale.economy.dto;

import com.marrowbyteale.economy.Material;
import com.marrowbyteale.economy.OfferKind;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Admin shop offer create/replace (design §7.3): a {@code MATERIAL} offer names a material, a {@code DESK_ITEM} offer
 * a desk item id, never both (checked by the service). {@code active} defaults to {@code true}.
 */
public record ShopOfferRequest(
        @NotNull(message = "Required.") OfferKind kind,
        Material material,
        @Positive(message = "Must be a positive id.") Long deskItemId,
        @NotNull(message = "Required.") @Min(value = 1, message = "1-100.") @Max(value = 100, message = "1-100.")
        Integer quantity,
        @NotNull(message = "Required.") @Min(value = 1, message = "1-100000.") @Max(value = 100_000, message = "1-100000.")
        Long price,
        Boolean active,
        @NotNull(message = "Required.") @Min(value = 1, message = "At least 1.") Integer position) {
}
