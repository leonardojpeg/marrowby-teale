package com.marrowbyteale.account.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.marrowbyteale.player.CharacterSprite;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Registration field rules of design §7.3 and §6.3, one valid and one invalid value at each limit. */
class RegistrationRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private static RegistrationRequest request(String username, String email, String password) {
        return new RegistrationRequest(username, email, password, CharacterSprite.SPRITE_1, true, true);
    }

    private static Set<String> invalidFields(RegistrationRequest request) {
        return validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    @Test
    void aTypicalRequestIsValid() {
        assertThat(invalidFields(request("ada_99", "ada@example.test", "correct horse"))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "abcdefghij0123456789", "A_b_9"})
    void usernamesAtTheLimitsAreValid(String username) {
        assertThat(invalidFields(request(username, "a@example.test", "0123456789"))).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab", "abcdefghij0123456789x", "has space", "dash-name", "admin", "Adm1n", "former_player",
            "S0me0ne", "marrowby_teale"})
    void badOrReservedUsernamesAreRefused(String username) {
        assertThat(invalidFields(request(username, "a@example.test", "0123456789"))).containsExactly("username");
    }

    @Test
    void usernameIsTrimmedBeforeValidation() {
        assertThat(request("  ada_99 ", "a@example.test", "0123456789").username()).isEqualTo("ada_99");
    }

    @Test
    void passwordLengthLimits() {
        assertThat(invalidFields(request("ada", "a@example.test", "a".repeat(10)))).isEmpty();
        assertThat(invalidFields(request("ada", "a@example.test", "a".repeat(9)))).containsExactly("password");
        assertThat(invalidFields(request("ada", "a@example.test", "a".repeat(64)))).isEmpty();
        assertThat(invalidFields(request("ada", "a@example.test", "a".repeat(65)))).containsExactly("password");
    }

    @Test
    void passwordByteLimitCountsUtf8() {
        // 24 three-byte characters are 72 bytes; 25 are 75.
        assertThat(invalidFields(request("ada", "a@example.test", "€".repeat(24)))).isEmpty();
        assertThat(invalidFields(request("ada", "a@example.test", "€".repeat(25)))).containsExactly("password");
    }

    @Test
    void emailMustBeValidAndAtMost254Characters() {
        String local = "a".repeat(64);
        String domain = "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(56) + ".test";
        assertThat((local + "@" + domain).length()).isEqualTo(254);
        assertThat(invalidFields(request("ada", local + "@" + domain, "0123456789"))).isEmpty();
        assertThat(invalidFields(request("ada", local + "@x" + domain, "0123456789"))).containsExactly("email");
        assertThat(invalidFields(request("ada", "not-an-email", "0123456789"))).containsExactly("email");
    }

    @Test
    void ageAndTermsMustBeConfirmed() {
        var request = new RegistrationRequest("ada", "a@example.test", "0123456789", CharacterSprite.SPRITE_1, false,
                null);
        assertThat(invalidFields(request)).containsExactlyInAnyOrder("ageConfirmed", "termsAccepted");
    }

    @Test
    void spriteIsRequired() {
        var request = new RegistrationRequest("ada", "a@example.test", "0123456789", null, true, true);
        assertThat(invalidFields(request)).containsExactly("characterSprite");
    }
}
