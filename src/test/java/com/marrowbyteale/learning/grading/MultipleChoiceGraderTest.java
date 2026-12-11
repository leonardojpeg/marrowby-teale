package com.marrowbyteale.learning.grading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.MultipleChoiceChallenge;
import com.marrowbyteale.content.dto.ChallengeRequest.Option;
import com.marrowbyteale.learning.grading.Answer.OptionAnswer;
import com.marrowbyteale.learning.grading.Answer.TextAnswer;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MultipleChoiceGraderTest {

    private final MultipleChoiceGrader grader = new MultipleChoiceGrader();
    private final MultipleChoiceChallenge challenge = GradingFixtures.build(GradingFixtures.multipleChoice(List.of(
            new Option("1", false), new Option("2", true), new Option("3", false))), MultipleChoiceChallenge.class);

    @ParameterizedTest
    @CsvSource({"0, false", "1, true", "2, false"})
    void onlyTheOptionMarkedCorrectIsRight(int index, boolean correct) {
        assertThat(grader.isCorrect(challenge, new OptionAnswer(index))).isEqualTo(correct);
    }

    @Test
    void anOptionOutsideTheListIsAShapeMismatch() {
        assertThatThrownBy(() -> grader.isCorrect(challenge, new OptionAnswer(3)))
                .isInstanceOfSatisfying(MarrowbyTealeException.class,
                        e -> assertThat(e.code()).isEqualTo(ProblemCode.ANSWER_SHAPE_MISMATCH));
        assertThatThrownBy(() -> grader.isCorrect(challenge, new OptionAnswer(-1)))
                .isInstanceOf(MarrowbyTealeException.class);
    }

    @Test
    void anotherKindOfAnswerIsAShapeMismatch() {
        assertThatThrownBy(() -> grader.isCorrect(challenge, new TextAnswer("2")))
                .isInstanceOfSatisfying(MarrowbyTealeException.class,
                        e -> assertThat(e.code()).isEqualTo(ProblemCode.ANSWER_SHAPE_MISMATCH));
    }
}
