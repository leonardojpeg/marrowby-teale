package com.marrowbyteale.progression;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.marrowbyteale.content.ScenarioTier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class XpCalculatorTest {

    @ParameterizedTest(name = "difficulty {0}, firstTry {1}, hint {2}, mentor {3}, reduced {4} -> {5}")
    @CsvSource({
            "1, false, false, false, false, 10",
            "2, false, false, false, false, 20",
            "3, false, false, false, false, 30",
            "1, true,  false, false, false, 15",
            "2, true,  false, false, false, 30",
            "3, true,  false, false, false, 45",
            "3, true,  true,  false, false, 30",
            "3, true,  false, true,  false, 30",
            "1, false, false, false, true,  3",
            "2, false, false, false, true,  5",
            "3, false, false, false, true,  8",
            "1, true,  false, false, true,  4",
            "3, true,  false, false, true,  11"
    })
    void correctAnswers(int difficulty, boolean firstTry, boolean hintUsed, boolean mentorUsed, boolean reduced,
            int xp) {
        assertThat(XpCalculator.forCorrectAnswer(difficulty, firstTry, hintUsed, mentorUsed, reduced)).isEqualTo(xp);
    }

    @ParameterizedTest
    @CsvSource({"BEST, false, 10", "GOOD, false, 7", "POOR, false, 3", "BEST, true, 3", "GOOD, true, 2",
            "POOR, true, 1"})
    void scenariosPayByTier(ScenarioTier tier, boolean reduced, int xp) {
        assertThat(XpCalculator.forScenario(tier, reduced)).isEqualTo(xp);
    }

    @ParameterizedTest
    @CsvSource({"1, 1", "2, 1", "3, 1", "6, 2", "7, 2", "10, 3", "14, 4", "15, 4", "30, 8", "45, 11"})
    void quarterRoundsHalfUpWithAMinimumOfOne(int xp, int quarter) {
        assertThat(XpCalculator.quarter(xp)).isEqualTo(quarter);
    }

    @Test
    void difficultyOutsideOneToThreeIsRefused() {
        assertThatThrownBy(() -> XpCalculator.forCorrectAnswer(0, false, false, false, false))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> XpCalculator.forCorrectAnswer(4, false, false, false, false))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
