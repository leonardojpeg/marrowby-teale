package com.marrowbyteale.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.marrowbyteale.common.RandomSource;
import com.marrowbyteale.content.dto.ChallengeRequest;
import com.marrowbyteale.content.dto.ChallengeView;
import com.marrowbyteale.learning.ShuffleService;
import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The player view of every seed challenge hides the answer (design §9.3, Requirement 6.8): no correct flag,
 * expected output, accepted answer, buggy line, accepted order, explanation or hint text appears in its JSON, and
 * the correct option does not sit at the same displayed position for every seed. Mapping each displayed position
 * back gives the stored option.
 */
class ChallengeViewMapperTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final List<Challenge> CHALLENGES = new ArrayList<>();
    private final ChallengeViewMapper mapper = new ChallengeViewMapper(new ShuffleService());

    @BeforeAll
    static void loadSeed() throws IOException {
        ContentAssembler assembler = new ContentAssembler(new RandomSource() {
            private final Random random = new Random(7);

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
                random.nextBytes(bytes);
            }
        });
        long id = 1;
        for (Resource file : new PathMatchingResourcePatternResolver()
                .getResources("classpath:seed/syllabus/chapter-*.json")) {
            JsonNode root;
            try (InputStream in = file.getInputStream()) {
                root = JSON.readTree(in);
            }
            for (JsonNode lesson : root.get("lessons")) {
                for (JsonNode entry : lesson.get("challenges")) {
                    ChallengeRequest request = JSON.treeToValue(entry.get("challenge"), ChallengeRequest.class);
                    Challenge challenge = assembler.newChallenge(request);
                    assembler.apply(request, challenge, null, Instant.EPOCH);
                    ReflectionTestUtils.setField(challenge, "id", id++);
                    CHALLENGES.add(challenge);
                }
            }
        }
        assertThat(CHALLENGES).hasSize(140);
    }

    @Test
    void noViewContainsAHiddenValue() {
        for (Challenge challenge : CHALLENGES) {
            String json = JSON.writeValueAsString(mapper.toView(challenge, 12345L));
            assertThat(json).as("challenge %d", challenge.getId())
                    .doesNotContain("\"correct\"", "expectedOutput", "acceptedAnswers", "buggyLine", "acceptedOrders",
                            "explanation", "\"tier\"", "Delta", "\"hint\"");
            assertThat(json).doesNotContain(quoted(challenge.getExplanation()));
            if (challenge.getHint() != null) {
                assertThat(json).doesNotContain(quoted(challenge.getHint()));
            }
            switch (challenge) {
                case PredictOutputChallenge po -> assertThat(json).doesNotContain(quoted(po.getExpectedOutput()));
                case FillInTheBlankChallenge fb -> fb.getAcceptedAnswers()
                        .forEach(answer -> assertThat(json).doesNotContain("\"" + answer + "\""));
                default -> { }
            }
        }
    }

    @Test
    void theCorrectOptionMovesBetweenSeedsAndMapsBack() {
        for (Challenge challenge : CHALLENGES) {
            if (!(challenge instanceof MultipleChoiceChallenge mc)) {
                continue;
            }
            int correct = IntStream.range(0, mc.getOptions().size())
                    .filter(i -> mc.getOptions().get(i).isCorrect()).findFirst().orElseThrow();
            Set<Integer> positions = new HashSet<>();
            // Run seeds are random longs (RandomSource.nextLong), so the test draws 50 of them, repeatably.
            Random seeds = new Random(mc.getId());
            for (int n = 0; n < 50; n++) {
                long seed = seeds.nextLong();
                ChallengeView view = mapper.toView(mc, seed);
                int shownAt = mapper.displayedOptionId(mc, seed, correct);
                positions.add(shownAt);
                assertThat(view.options().get(shownAt).text()).isEqualTo(mc.getOptions().get(correct).getText());
                for (ChallengeView.OptionView option : view.options()) {
                    int stored = mapper.storedOptionIndex(mc, seed, option.optionId());
                    assertThat(mc.getOptions().get(stored).getText()).isEqualTo(option.text());
                }
            }
            assertThat(positions).as("challenge %d", mc.getId()).hasSizeGreaterThan(1);
        }
    }

    @Test
    void aViewDependsOnlyOnItsSeed() {
        Challenge first = CHALLENGES.getFirst();
        assertThat(mapper.toView(first, 99L)).isEqualTo(mapper.toView(first, 99L));
    }

    private static String quoted(String text) {
        return JSON.writeValueAsString(text);
    }
}
