package com.marrowbyteale.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Login body (design §7.3); a password longer than 128 characters is simply wrong, never a hint. */
public record LoginRequest(
        @NotBlank(message = "Required.") @Size(max = 254, message = "At most 254 characters.") String email,
        @NotNull(message = "Required.") @Size(min = 1, max = 128, message = "1-128 characters.") String password) {
}
