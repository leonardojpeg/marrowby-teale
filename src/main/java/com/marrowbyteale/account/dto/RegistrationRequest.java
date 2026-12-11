package com.marrowbyteale.account.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.marrowbyteale.common.validation.ValidPassword;
import com.marrowbyteale.common.validation.ValidUsername;
import com.marrowbyteale.player.CharacterSprite;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Registration body (design §7.3). There is deliberately no role field: every registration creates a PLAYER
 * (Requirement 2.10), and an extra {@code "role"} in the JSON is ignored instead of refused.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RegistrationRequest(
        @NotNull(message = "Required.") @ValidUsername String username,
        @NotBlank(message = "Required.") @Email(message = "Enter a valid email address.")
        @Size(max = 254, message = "At most 254 characters.") String email,
        @NotNull(message = "Required.") @ValidPassword String password,
        @NotNull(message = "Required.") CharacterSprite characterSprite,
        @NotNull(message = "Required.") @AssertTrue(message = "Please confirm you are at least 14 years old.") Boolean ageConfirmed,
        @NotNull(message = "Required.") @AssertTrue(message = "Please accept the terms.") Boolean termsAccepted) {

    public RegistrationRequest {
        username = username == null ? null : username.strip();
        email = email == null ? null : email.strip();
    }
}
