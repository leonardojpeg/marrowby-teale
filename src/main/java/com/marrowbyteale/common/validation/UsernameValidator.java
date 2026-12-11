package com.marrowbyteale.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Checks {@link ValidUsername}; the offensive-word list of §6.3 is Future Work in the presentation slice. */
public class UsernameValidator implements ConstraintValidator<ValidUsername, String> {

    public static final Pattern PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,20}$");

    /** Reserved names in their normalised form; "Someone" and "Former player" label hidden and deleted players. */
    private static final Set<String> RESERVED = Set.of("admin", "administrator", "marrowbyteale", "mentor",
            "someone", "formerplayer", "system", "support", "moderator");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        if (!PATTERN.matcher(value).matches()) {
            return false;
        }
        if (isReserved(value)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("This username is reserved.").addConstraintViolation();
            return false;
        }
        return true;
    }

    static boolean isReserved(String username) {
        return RESERVED.contains(normalise(username));
    }

    /** Lower case, common digit-for-letter substitutions undone and underscores removed (design §6.3). */
    static String normalise(String username) {
        StringBuilder normalised = new StringBuilder(username.length());
        for (char c : username.toLowerCase(Locale.ROOT).toCharArray()) {
            switch (c) {
                case '0' -> normalised.append('o');
                case '1' -> normalised.append('i');
                case '3' -> normalised.append('e');
                case '4' -> normalised.append('a');
                case '5' -> normalised.append('s');
                case '7' -> normalised.append('t');
                case '_' -> { }
                default -> normalised.append(c);
            }
        }
        return normalised.toString();
    }
}
