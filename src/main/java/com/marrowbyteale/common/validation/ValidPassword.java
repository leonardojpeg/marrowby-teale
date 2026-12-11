package com.marrowbyteale.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Password policy of design §6.3: 10 to 64 characters and at most 72 bytes in UTF-8, because BCrypt ignores
 * everything after byte 72. {@code null} is left to {@code @NotNull}.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordValidator.class)
public @interface ValidPassword {

    String message() default "Use 10-64 characters (at most 72 bytes).";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
