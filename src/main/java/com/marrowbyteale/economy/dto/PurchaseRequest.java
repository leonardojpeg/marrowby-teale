package com.marrowbyteale.economy.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Purchase body (design §7.3): 1-99 packs of a material, exactly 1 desk item (checked by the service). */
public record PurchaseRequest(
        @NotNull(message = "Required.") @Positive(message = "Must be a positive id.") Long offerId,
        @NotNull(message = "Required.") @Min(value = 1, message = "1-99.") @Max(value = 99, message = "1-99.")
        Integer quantity) {
}
