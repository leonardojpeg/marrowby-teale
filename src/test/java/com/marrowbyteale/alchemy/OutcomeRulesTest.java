package com.marrowbyteale.alchemy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** What a failure does at each target (design §12.2 step 9) and the level an outcome leaves. */
class OutcomeRulesTest {

    @ParameterizedTest(name = "+{0}: without duck {1}, with duck {2}")
    @CsvSource({
            "1, FAILED_KEPT, FAILED_KEPT",
            "3, FAILED_KEPT, FAILED_KEPT",
            "4, FAILED_RESET, SAVED_BY_DUCK",
            "9, FAILED_RESET, SAVED_BY_DUCK",
            "10, DESTROYED, SAVED_BY_DUCK",
            "15, DESTROYED, SAVED_BY_DUCK"})
    void failureByTarget(int target, EnhancementOutcome withoutDuck, EnhancementOutcome withDuck) {
        FailureBand band = FailureBand.forTarget(target);
        assertThat(EnhancementOutcome.failure(band, false)).isEqualTo(withoutDuck);
        assertThat(EnhancementOutcome.failure(band, true)).isEqualTo(withDuck);
    }

    @ParameterizedTest(name = "{0} from +6 leaves +{1}")
    @CsvSource({"SUCCESS, 7", "FAILED_KEPT, 6", "FAILED_RESET, 0", "SAVED_BY_DUCK, 6", "DESTROYED, 6"})
    void levelAfter(EnhancementOutcome outcome, int level) {
        assertThat(outcome.levelAfter(6)).isEqualTo(level);
    }
}
