package com.marrowbyteale.reward;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GlowTierTest {

    @ParameterizedTest
    @CsvSource({"0,NONE", "6,NONE", "7,TIER_1", "9,TIER_1", "10,TIER_2", "12,TIER_2", "13,TIER_3", "14,TIER_3",
            "15,TIER_4"})
    void tiersStartAtSevenTenThirteenAndFifteen(int level, GlowTier expected) {
        assertThat(GlowTier.forLevel(level)).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 16})
    void levelsOutsideZeroToFifteenAreRefused(int level) {
        assertThatThrownBy(() -> GlowTier.forLevel(level)).isInstanceOf(IllegalArgumentException.class);
    }
}
