package com.marrowbyteale.learning.grading;

import com.marrowbyteale.common.RandomSource;
import com.marrowbyteale.content.Challenge;
import com.marrowbyteale.content.ContentAssembler;
import com.marrowbyteale.content.Topic;
import com.marrowbyteale.content.dto.ChallengeRequest;
import com.marrowbyteale.content.dto.ChallengeRequest.Option;
import java.time.Instant;
import java.util.List;
import java.util.Random;

/** Builds challenge entities the way the admin services do, through {@link ContentAssembler}, without Spring. */
final class GradingFixtures {

    private static final String PROMPT = "Try it.";
    private static final String EXPLANATION = "Because.";

    private GradingFixtures() {
    }

    /** Line keys come from a seeded {@link Random} instead of {@code SecureRandom}, so test runs repeat exactly. */
    static ContentAssembler assembler() {
        return new ContentAssembler(new RandomSource() {
            private final Random random = new Random(42);

            @Override
            public int nextInt(int bound) {
                return random.nextInt(bound);
            }

            @Override
            public long nextLong() {
                return random.nextLong();
            }

            @Override
            public void nextBytes(byte[] bytes) {
                throw new UnsupportedOperationException();
            }
        });
    }

    static <T extends Challenge> T build(ChallengeRequest request, Class<T> type) {
        ContentAssembler assembler = assembler();
        Challenge challenge = assembler.newChallenge(request);
        assembler.apply(request, challenge, null, Instant.EPOCH);
        return type.cast(challenge);
    }

    static ChallengeRequest.MultipleChoice multipleChoice(List<Option> options) {
        return new ChallengeRequest.MultipleChoice(1L, 1, 1, Topic.BASICS, PROMPT, EXPLANATION, null, false, null,
                null, options);
    }

    static ChallengeRequest.PredictOutput predictOutput(String expectedOutput) {
        return new ChallengeRequest.PredictOutput(1L, 1, 1, Topic.BASICS, PROMPT, EXPLANATION, null, false, null,
                "System.out.println(x);", expectedOutput);
    }

    static ChallengeRequest.FillInTheBlank fillInTheBlank(List<String> acceptedAnswers) {
        return new ChallengeRequest.FillInTheBlank(1L, 1, 1, Topic.BASICS, PROMPT, EXPLANATION, null, false, null,
                "{{blank}} x = 1;", acceptedAnswers);
    }

    static ChallengeRequest.SpotTheBug spotTheBug(String code, int buggyLine, List<Option> fixes) {
        return new ChallengeRequest.SpotTheBug(1L, 1, 1, Topic.BASICS, PROMPT, EXPLANATION, null, false, null, code,
                buggyLine, fixes);
    }

    static ChallengeRequest.OrderLines orderLines(List<String> lines, List<String> acceptedOrders) {
        return new ChallengeRequest.OrderLines(1L, 1, 1, Topic.BASICS, PROMPT, EXPLANATION, null, false, null, lines,
                acceptedOrders);
    }
}
