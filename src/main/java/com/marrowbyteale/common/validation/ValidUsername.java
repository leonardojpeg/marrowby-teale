package com.marrowbyteale.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Username rules of design §6.3: {@code ^[A-Za-z0-9_]{3,20}$} and not a reserved name after the substitution map.
 * {@code null} is left to {@code @NotNull}.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UsernameValidator.class)
public @interface ValidUsername {

    String message() default "Use 3-20 letters, digits or underscores.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
