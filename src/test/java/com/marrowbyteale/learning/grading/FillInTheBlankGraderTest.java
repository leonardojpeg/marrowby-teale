package com.marrowbyteale.learning.grading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.content.FillInTheBlankChallenge;
import com.marrowbyteale.learning.grading.Answer.TextAnswer;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FillInTheBlankGraderTest {

    private final FillInTheBlankGrader grader = new FillInTheBlankGrader();
    private final FillInTheBlankChallenge challenge = GradingFixtures.build(
            GradingFixtures.fillInTheBlank(List.of("int", "var")), FillInTheBlankChallenge.class);

    @ParameterizedTest
    @CsvSource(value = {"int|true", "var|true", "'  int '|true", "Int|false", "INT|false", "long|false",
            "in t|false", "''|false"}, delimiter = '|')
    void stripsThenComparesCaseSensitively(String text, boolean correct) {
        assertThat(grader.isCorrect(challenge, new TextAnswer(text))).isEqualTo(correct);
    }

    @Test
    void aMissingTextIsAShapeMismatch() {
        assertThatThrownBy(() -> grader.isCorrect(challenge, new TextAnswer(null)))
                .isInstanceOf(MarrowbyTealeException.class);
    }
}
