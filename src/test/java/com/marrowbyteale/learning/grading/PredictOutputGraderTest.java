package com.marrowbyteale.learning.grading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.content.PredictOutputChallenge;
import com.marrowbyteale.learning.grading.Answer.OptionAnswer;
import com.marrowbyteale.learning.grading.Answer.TextAnswer;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PredictOutputGraderTest {

    private final PredictOutputGrader grader = new PredictOutputGrader();
    private final PredictOutputChallenge challenge =
            GradingFixtures.build(GradingFixtures.predictOutput("Total: 12\nDone"), PredictOutputChallenge.class);

    static Stream<Arguments> answers() {
        return Stream.of(
                Arguments.of("Total: 12\nDone", true),
                Arguments.of("Total: 12\r\nDone", true),
                Arguments.of("Total: 12\rDone", true),
                Arguments.of("  Total: 12\nDone\n\n", true),
                Arguments.of("\tTotal: 12\nDone ", true),
                Arguments.of("total: 12\nDone", false),
                Arguments.of("Total:  12\nDone", false),
                Arguments.of("Total: 12 \nDone", false),
                Arguments.of("Total: 12\n\nDone", false),
                Arguments.of("Total: 12", false),
                Arguments.of("", false));
    }

    @ParameterizedTest
    @MethodSource("answers")
    void comparesExactlyAfterLineEndingsAndOuterWhitespace(String text, boolean correct) {
        assertThat(grader.isCorrect(challenge, new TextAnswer(text))).isEqualTo(correct);
    }

    @Test
    void aMissingTextOrAnotherKindOfAnswerIsAShapeMismatch() {
        assertThatThrownBy(() -> grader.isCorrect(challenge, new TextAnswer(null)))
                .isInstanceOf(MarrowbyTealeException.class);
        assertThatThrownBy(() -> grader.isCorrect(challenge, new OptionAnswer(0)))
                .isInstanceOf(MarrowbyTealeException.class);
    }
}
