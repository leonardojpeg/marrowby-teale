package com.marrowbyteale.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.nio.charset.StandardCharsets;

/** Checks {@link ValidPassword}; the common-password list of §6.3 is Future Work in the presentation slice. */
public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    public static final int MAX_BYTES = 72;

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        int characters = value.codePointCount(0, value.length());
        return characters >= 10 && characters <= 64 && value.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES;
    }
}
