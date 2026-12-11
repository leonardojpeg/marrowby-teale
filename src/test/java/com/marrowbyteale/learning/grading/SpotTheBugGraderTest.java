package com.marrowbyteale.learning.grading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.content.SpotTheBugChallenge;
import com.marrowbyteale.content.dto.ChallengeRequest.Option;
import com.marrowbyteale.learning.grading.Answer.BugAnswer;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SpotTheBugGraderTest {

    private final SpotTheBugGrader grader = new SpotTheBugGrader();
    private final SpotTheBugChallenge challenge = GradingFixtures.build(GradingFixtures.spotTheBug(
            "int a = 1;\nint b = 2\nint c = a + b;", 2,
            List.of(new Option("Remove int", false), new Option("Add ;", true))), SpotTheBugChallenge.class);

    @ParameterizedTest(name = "line {0}, fix {1} -> {2}")
    @CsvSource({"2, 1, true", "2, 0, false", "1, 1, false", "3, 1, false", "1, 0, false"})
    void bothTheLineAndTheFixMustBeRight(int line, int fix, boolean correct) {
        assertThat(grader.isCorrect(challenge, new BugAnswer(line, fix))).isEqualTo(correct);
    }

    @ParameterizedTest(name = "line {0}, fix {1}")
    @CsvSource({"0, 1", "4, 1", "2, 2", "2, -1"})
    void aLineOrFixOutsideTheChallengeIsAShapeMismatch(int line, int fix) {
        assertThatThrownBy(() -> grader.isCorrect(challenge, new BugAnswer(line, fix)))
                .isInstanceOf(MarrowbyTealeException.class);
    }
}
