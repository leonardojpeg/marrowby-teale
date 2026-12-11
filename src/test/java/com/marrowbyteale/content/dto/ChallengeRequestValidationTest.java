package com.marrowbyteale.content.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.marrowbyteale.content.ScenarioTier;
import com.marrowbyteale.content.Topic;
import com.marrowbyteale.content.dto.ChallengeRequest.Option;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/** Field limits of the admin challenge requests (design §7.3) and their JSON type selection. */
class ChallengeRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;
    private static final JsonMapper JSON = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private static Set<String> invalidFields(Object request) {
        return validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    private static ChallengeRequest.MultipleChoice multipleChoice(int difficulty, String prompt, List<Option> options) {
        return new ChallengeRequest.MultipleChoice(1L, 1, difficulty, Topic.BASICS, prompt, "Because.", null, null,
                null, null, options);
    }

    private static List<Option> options(int count) {
        return Collections.nCopies(count, new Option("an option", false));
    }

    @Test
    void multipleChoiceLimits() {
        assertThat(invalidFields(multipleChoice(1, "p".repeat(2000), options(2)))).isEmpty();
        assertThat(invalidFields(multipleChoice(3, "p", options(6)))).isEmpty();
        assertThat(invalidFields(multipleChoice(0, "p", options(2)))).containsExactly("difficulty");
        assertThat(invalidFields(multipleChoice(4, "p", options(2)))).containsExactly("difficulty");
        assertThat(invalidFields(multipleChoice(1, "p".repeat(2001), options(2)))).containsExactly("prompt");
        assertThat(invalidFields(multipleChoice(1, "  ", options(2)))).containsExactly("prompt");
        assertThat(invalidFields(multipleChoice(1, "p", options(1)))).containsExactly("options");
        assertThat(invalidFields(multipleChoice(1, "p", options(7)))).containsExactly("options");
        assertThat(invalidFields(multipleChoice(1, "p", List.of(new Option("x".repeat(301), true), new Option("y", false)))))
                .containsExactly("options[0].text");
    }

    @Test
    void scenarioDeltasStayWithinTen() {
        var bad = new ChallengeRequest.WorkplaceScenario(1L, 1, 1, Topic.OTHER, "What now?", "It depends.", null, null,
                null, List.of(new ChallengeRequest.ScenarioOption("Do it", ScenarioTier.BEST, 11, 0, -10),
                        new ChallengeRequest.ScenarioOption("Wait", ScenarioTier.POOR, 0, 0, 0)));
        assertThat(invalidFields(bad)).containsExactly("options[0].securityDelta");
    }

    @Test
    void acceptedOrdersMustBeCommaSeparatedIndexes() {
        var bad = new ChallengeRequest.OrderLines(1L, 1, 1, Topic.BASICS, "Order.", "So.", null, null, null,
                List.of("a", "b", "c"), List.of("2, 0, 1"));
        assertThat(invalidFields(bad)).singleElement().asString().startsWith("acceptedOrders[0]");
    }

    @Test
    void theTypeFieldPicksTheRecord() {
        ChallengeRequest request = JSON.readValue("""
                {"type":"PREDICT_OUTPUT","lessonId":3,"position":2,"difficulty":1,"topic":"BASICS",
                 "prompt":"What prints?","explanation":"It adds.","code":"  System.out.println(1 + 1);\\n",
                 "expectedOutput":"2"}""", ChallengeRequest.class);
        assertThat(request).isInstanceOf(ChallengeRequest.PredictOutput.class);
        assertThat(((ChallengeRequest.PredictOutput) request).code()).startsWith("  System");
    }

    @Test
    void unknownFieldsAndUnknownTypesAreRefused() {
        assertThatThrownBy(() -> JSON.readValue("""
                {"type":"PREDICT_OUTPUT","lessonId":3,"position":2,"difficulty":1,"topic":"BASICS",
                 "prompt":"p","explanation":"e","code":"c","expectedOutput":"o","answer":"o"}""", ChallengeRequest.class))
                .hasMessageContaining("answer");
        assertThatThrownBy(() -> JSON.readValue("{\"type\":\"ESSAY\"}", ChallengeRequest.class))
                .hasMessageContaining("ESSAY");
    }
}
