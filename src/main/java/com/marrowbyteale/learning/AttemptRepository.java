package com.marrowbyteale.learning;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {

    /** Whether this is not the player's first attempt at the challenge (the first-try bonus, design §10.1). */
    boolean existsByPlayerIdAndChallengeId(Long playerId, Long challengeId);

    /** The repeat rule for gradable challenges (§9.5 step 3, Q22): answered correctly in an earlier run. */
    boolean existsByPlayerIdAndChallengeIdAndCorrectTrueAndRunIdNot(Long playerId, Long challengeId, Long runId);

    /** The repeat rule for workplace scenarios: answered at all in an earlier run. */
    boolean existsByPlayerIdAndChallengeIdAndRunIdNot(Long playerId, Long challengeId, Long runId);

    boolean existsByChallengeId(Long challengeId);
}
