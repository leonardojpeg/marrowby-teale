package com.marrowbyteale.content.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.marrowbyteale.content.ChallengeType;
import com.marrowbyteale.content.ScenarioTier;
import com.marrowbyteale.content.Topic;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Admin challenge create/replace (design §7.3 "Admin challenge"), one record per type, chosen by the JSON field
 * {@code type}. Code, expected output and accepted answers keep their whitespace; prose fields are trimmed.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ChallengeRequest.MultipleChoice.class, name = "MULTIPLE_CHOICE"),
        @JsonSubTypes.Type(value = ChallengeRequest.PredictOutput.class, name = "PREDICT_OUTPUT"),
        @JsonSubTypes.Type(value = ChallengeRequest.SpotTheBug.class, name = "SPOT_THE_BUG"),
        @JsonSubTypes.Type(value = ChallengeRequest.FillInTheBlank.class, name = "FILL_IN_THE_BLANK"),
        @JsonSubTypes.Type(value = ChallengeRequest.OrderLines.class, name = "ORDER_LINES"),
        @JsonSubTypes.Type(value = ChallengeRequest.WorkplaceScenario.class, name = "WORKPLACE_SCENARIO")
})
public sealed interface ChallengeRequest {

    String REQUIRED = "Required.";

    Long lessonId();

    Integer position();

    Integer difficulty();

    Topic topic();

    String prompt();

    String explanation();

    String hint();

    Boolean beyondNotes();

    String sourceRef();

    ChallengeType challengeType();

    record Option(
            @NotBlank(message = REQUIRED) @Size(max = 300, message = "1-300 characters.") String text,
            @NotNull(message = REQUIRED) Boolean correct) {

        public Option {
            text = ChapterRequest.strip(text);
        }
    }

    record ScenarioOption(
            @NotBlank(message = REQUIRED) @Size(max = 300, message = "1-300 characters.") String text,
            @NotNull(message = REQUIRED) ScenarioTier tier,
            @NotNull(message = REQUIRED) @Min(value = -10, message = "-10 to 10.") @Max(value = 10, message = "-10 to 10.")
            Integer securityDelta,
            @NotNull(message = REQUIRED) @Min(value = -10, message = "-10 to 10.") @Max(value = 10, message = "-10 to 10.")
            Integer operationsDelta,
            @NotNull(message = REQUIRED) @Min(value = -10, message = "-10 to 10.") @Max(value = 10, message = "-10 to 10.")
            Integer managementDelta) {

        public ScenarioOption {
            text = ChapterRequest.strip(text);
        }
    }

    record MultipleChoice(
            @NotNull(message = REQUIRED) @Positive(message = "Must be a positive id.") Long lessonId,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "At least 1.") Integer position,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "1-3.") @Max(value = 3, message = "1-3.") Integer difficulty,
            @NotNull(message = REQUIRED) Topic topic,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String prompt,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String explanation,
            @Size(max = 500, message = "At most 500 characters.") String hint,
            Boolean beyondNotes,
            @Size(max = 120, message = "At most 120 characters.") String sourceRef,
            @Size(max = 4000, message = "At most 4000 characters.") String code,
            @NotNull(message = REQUIRED) @Size(min = 2, max = 6, message = "2-6 options.") List<@Valid @NotNull Option> options)
            implements ChallengeRequest {

        public MultipleChoice {
            prompt = ChapterRequest.strip(prompt);
            explanation = ChapterRequest.strip(explanation);
            hint = ChapterRequest.strip(hint);
            sourceRef = ChapterRequest.strip(sourceRef);
        }

        @Override
        public ChallengeType challengeType() {
            return ChallengeType.MULTIPLE_CHOICE;
        }
    }

    record PredictOutput(
            @NotNull(message = REQUIRED) @Positive(message = "Must be a positive id.") Long lessonId,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "At least 1.") Integer position,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "1-3.") @Max(value = 3, message = "1-3.") Integer difficulty,
            @NotNull(message = REQUIRED) Topic topic,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String prompt,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String explanation,
            @Size(max = 500, message = "At most 500 characters.") String hint,
            Boolean beyondNotes,
            @Size(max = 120, message = "At most 120 characters.") String sourceRef,
            @NotEmpty(message = REQUIRED) @Size(max = 4000, message = "1-4000 characters.") String code,
            @NotEmpty(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String expectedOutput)
            implements ChallengeRequest {

        public PredictOutput {
            prompt = ChapterRequest.strip(prompt);
            explanation = ChapterRequest.strip(explanation);
            hint = ChapterRequest.strip(hint);
            sourceRef = ChapterRequest.strip(sourceRef);
        }

        @Override
        public ChallengeType challengeType() {
            return ChallengeType.PREDICT_OUTPUT;
        }
    }

    record SpotTheBug(
            @NotNull(message = REQUIRED) @Positive(message = "Must be a positive id.") Long lessonId,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "At least 1.") Integer position,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "1-3.") @Max(value = 3, message = "1-3.") Integer difficulty,
            @NotNull(message = REQUIRED) Topic topic,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String prompt,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String explanation,
            @Size(max = 500, message = "At most 500 characters.") String hint,
            Boolean beyondNotes,
            @Size(max = 120, message = "At most 120 characters.") String sourceRef,
            @NotEmpty(message = REQUIRED) @Size(max = 4000, message = "1-4000 characters.") String code,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "At least 1.") Integer buggyLine,
            @NotNull(message = REQUIRED) @Size(min = 2, max = 5, message = "2-5 fix options.") List<@Valid @NotNull Option> fixOptions)
            implements ChallengeRequest {

        public SpotTheBug {
            prompt = ChapterRequest.strip(prompt);
            explanation = ChapterRequest.strip(explanation);
            hint = ChapterRequest.strip(hint);
            sourceRef = ChapterRequest.strip(sourceRef);
        }

        @Override
        public ChallengeType challengeType() {
            return ChallengeType.SPOT_THE_BUG;
        }
    }

    record FillInTheBlank(
            @NotNull(message = REQUIRED) @Positive(message = "Must be a positive id.") Long lessonId,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "At least 1.") Integer position,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "1-3.") @Max(value = 3, message = "1-3.") Integer difficulty,
            @NotNull(message = REQUIRED) Topic topic,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String prompt,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String explanation,
            @Size(max = 500, message = "At most 500 characters.") String hint,
            Boolean beyondNotes,
            @Size(max = 120, message = "At most 120 characters.") String sourceRef,
            @NotEmpty(message = REQUIRED) @Size(max = 4000, message = "1-4000 characters.") String codeTemplate,
            @NotNull(message = REQUIRED) @Size(min = 1, max = 10, message = "1-10 accepted answers.")
            List<@NotEmpty(message = REQUIRED) @Size(max = 200, message = "1-200 characters.") String> acceptedAnswers)
            implements ChallengeRequest {

        public FillInTheBlank {
            prompt = ChapterRequest.strip(prompt);
            explanation = ChapterRequest.strip(explanation);
            hint = ChapterRequest.strip(hint);
            sourceRef = ChapterRequest.strip(sourceRef);
        }

        @Override
        public ChallengeType challengeType() {
            return ChallengeType.FILL_IN_THE_BLANK;
        }
    }

    record OrderLines(
            @NotNull(message = REQUIRED) @Positive(message = "Must be a positive id.") Long lessonId,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "At least 1.") Integer position,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "1-3.") @Max(value = 3, message = "1-3.") Integer difficulty,
            @NotNull(message = REQUIRED) Topic topic,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String prompt,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String explanation,
            @Size(max = 500, message = "At most 500 characters.") String hint,
            Boolean beyondNotes,
            @Size(max = 120, message = "At most 120 characters.") String sourceRef,
            @NotNull(message = REQUIRED) @Size(min = 3, max = 15, message = "3-15 lines.")
            List<@NotEmpty(message = REQUIRED) @Size(max = 200, message = "1-200 characters.") String> lines,
            @Size(max = 5, message = "At most 5 alternative orders.")
            List<@NotNull(message = REQUIRED) @Size(max = 34, message = "At most 34 characters.")
                    @Pattern(regexp = "^\\d{1,2}(,\\d{1,2})*$", message = "Comma-separated indexes such as 2,0,1,3.")
                    String> acceptedOrders)
            implements ChallengeRequest {

        public OrderLines {
            prompt = ChapterRequest.strip(prompt);
            explanation = ChapterRequest.strip(explanation);
            hint = ChapterRequest.strip(hint);
            sourceRef = ChapterRequest.strip(sourceRef);
            acceptedOrders = acceptedOrders == null ? List.of() : acceptedOrders;
        }

        @Override
        public ChallengeType challengeType() {
            return ChallengeType.ORDER_LINES;
        }
    }

    record WorkplaceScenario(
            @NotNull(message = REQUIRED) @Positive(message = "Must be a positive id.") Long lessonId,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "At least 1.") Integer position,
            @NotNull(message = REQUIRED) @Min(value = 1, message = "1-3.") @Max(value = 3, message = "1-3.") Integer difficulty,
            @NotNull(message = REQUIRED) Topic topic,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String prompt,
            @NotBlank(message = REQUIRED) @Size(max = 2000, message = "1-2000 characters.") String explanation,
            @Size(max = 500, message = "At most 500 characters.") String hint,
            Boolean beyondNotes,
            @Size(max = 120, message = "At most 120 characters.") String sourceRef,
            @NotNull(message = REQUIRED) @Size(min = 2, max = 4, message = "2-4 options.")
            List<@Valid @NotNull ScenarioOption> options)
            implements ChallengeRequest {

        public WorkplaceScenario {
            prompt = ChapterRequest.strip(prompt);
            explanation = ChapterRequest.strip(explanation);
            hint = ChapterRequest.strip(hint);
            sourceRef = ChapterRequest.strip(sourceRef);
        }

        @Override
        public ChallengeType challengeType() {
            return ChallengeType.WORKPLACE_SCENARIO;
        }
    }
}
