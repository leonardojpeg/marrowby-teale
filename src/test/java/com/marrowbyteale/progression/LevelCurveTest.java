package com.marrowbyteale.progression;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LevelCurveTest {

    @ParameterizedTest
    @CsvSource({"1, 0", "2, 100", "3, 221", "4, 365", "10, 1824", "35, 27149"})
    void thresholdsFollowTheCurve(int level, long xp) {
        assertThat(LevelCurve.threshold(level)).isEqualTo(xp);
    }

    @Test
    void everyLevelCostsMoreThanTheOneBefore() {
        for (int level = 2; level < LevelCurve.MAX_LEVEL; level++) {
            assertThat(LevelCurve.costToNext(level)).isGreaterThan(LevelCurve.costToNext(level - 1));
            assertThat(LevelCurve.costToNext(level)).isEqualTo((long) (level + 9) * (level + 9));
        }
    }

    @ParameterizedTest
    @CsvSource({"0, 1", "99, 1", "100, 2", "220, 2", "221, 3", "1823, 9", "1824, 10", "27148, 34", "27149, 35",
            "1000000, 35"})
    void levelForFindsTheHighestThresholdReached(long totalXp, int level) {
        assertThat(LevelCurve.levelFor(totalXp)).isEqualTo(level);
    }

    @Test
    void levelForAgreesWithEveryThreshold() {
        for (int level = 1; level <= LevelCurve.MAX_LEVEL; level++) {
            long threshold = LevelCurve.threshold(level);
            assertThat(LevelCurve.levelFor(threshold)).isEqualTo(level);
            if (level > 1) {
                assertThat(LevelCurve.levelFor(threshold - 1)).isEqualTo(level - 1);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"1, Intern", "5, Intern", "6, Junior Developer", "10, Junior Developer", "11, Developer",
            "16, Senior Developer", "21, Tech Lead", "26, Staff Engineer", "30, Staff Engineer",
            "31, Principal Engineer", "35, Principal Engineer"})
    void titlesComeInBandsOfFive(int level, String title) {
        assertThat(LevelCurve.titleFor(level)).isEqualTo(title);
    }

    @Test
    void outOfRangeInputsAreRefused() {
        assertThatThrownBy(() -> LevelCurve.levelFor(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> LevelCurve.threshold(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> LevelCurve.titleFor(36)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> LevelCurve.costToNext(35)).isInstanceOf(IllegalArgumentException.class);
    }
}
