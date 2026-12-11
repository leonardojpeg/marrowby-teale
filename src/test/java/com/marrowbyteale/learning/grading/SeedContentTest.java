package com.marrowbyteale.learning.grading;

import static org.assertj.core.api.Assertions.assertThat;

import com.marrowbyteale.content.Challenge;
import com.marrowbyteale.content.ChoiceOption;
import com.marrowbyteale.content.CodeLine;
import com.marrowbyteale.content.FillInTheBlankChallenge;
import com.marrowbyteale.content.MultipleChoiceChallenge;
import com.marrowbyteale.content.OrderLinesChallenge;
import com.marrowbyteale.content.PredictOutputChallenge;
import com.marrowbyteale.content.SpotTheBugChallenge;
import com.marrowbyteale.content.WorkplaceScenarioChallenge;
import com.marrowbyteale.content.dto.ChallengeRequest;
import com.marrowbyteale.learning.grading.Answer.BugAnswer;
import com.marrowbyteale.learning.grading.Answer.LineOrderAnswer;
import com.marrowbyteale.learning.grading.Answer.OptionAnswer;
import com.marrowbyteale.learning.grading.Answer.TextAnswer;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Every challenge of the committed seed is answerable: its grader accepts the seed's own correct answer and refuses
 * a wrong one. This catches a seed whose answer key the graders read differently from the author's intent.
 */
class SeedContentTest {

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final GraderRegistry graders = new GraderRegistry(List.of(new MultipleChoiceGrader(),
            new PredictOutputGrader(), new FillInTheBlankGrader(), new SpotTheBugGrader(), new OrderLinesGrader()));

    @Test
    void everySeedChallengeAcceptsItsAnswerAndRefusesAWrongOne() throws IOException {
        int total = 0;
        int gradable = 0;
        for (Resource file : new PathMatchingResourcePatternResolver()
                .getResources("classpath:seed/syllabus/chapter-*.json")) {
            JsonNode root;
            try (InputStream in = file.getInputStream()) {
                root = mapper.readTree(in);
            }
            for (JsonNode lesson : root.get("lessons")) {
                for (JsonNode entry : lesson.get("challenges")) {
                    String seedId = entry.get("seedId").asString();
                    ChallengeRequest request = mapper.treeToValue(entry.get("challenge"), ChallengeRequest.class);
                    Challenge challenge = GradingFixtures.build(request, Challenge.class);
                    total++;
                    if (challenge instanceof WorkplaceScenarioChallenge) {
                        assertThat(challenge.isGradable()).as(seedId).isFalse();
                        continue;
                    }
                    gradable++;
                    assertThat(graders.isCorrect(challenge, correctAnswer(challenge))).as(seedId + " correct").isTrue();
                    for (Answer wrong : wrongAnswers(challenge)) {
                        assertThat(graders.isCorrect(challenge, wrong)).as(seedId + " wrong " + wrong).isFalse();
                    }
                }
            }
        }
        assertThat(total).isEqualTo(140);
        assertThat(gradable).isEqualTo(120);
    }

    private static Answer correctAnswer(Challenge challenge) {
        return switch (challenge) {
            case MultipleChoiceChallenge c -> new OptionAnswer(correctIndex(c.getOptions()));
            case PredictOutputChallenge c -> new TextAnswer(c.getExpectedOutput());
            case FillInTheBlankChallenge c -> new TextAnswer(c.getAcceptedAnswers().getFirst());
            case SpotTheBugChallenge c -> new BugAnswer(c.getBuggyLine(), correctIndex(c.getFixOptions()));
            case OrderLinesChallenge c -> new LineOrderAnswer(c.getLines().stream().map(CodeLine::getLineKey).toList());
            default -> throw new IllegalArgumentException(challenge.type().name());
        };
    }

    private static List<Answer> wrongAnswers(Challenge challenge) {
        return switch (challenge) {
            case MultipleChoiceChallenge c -> List.of(new OptionAnswer(otherIndex(c.getOptions())));
            case PredictOutputChallenge c -> List.of(new TextAnswer(c.getExpectedOutput() + "\nand more"));
            case FillInTheBlankChallenge c -> List.of(new TextAnswer("not an answer at all"));
            case SpotTheBugChallenge c -> {
                List<Answer> wrong = new ArrayList<>();
                wrong.add(new BugAnswer(c.getBuggyLine(), otherIndex(c.getFixOptions())));
                if (c.getCode().lines().count() > 1) {
                    int otherLine = c.getBuggyLine() == 1 ? 2 : 1;
                    wrong.add(new BugAnswer(otherLine, correctIndex(c.getFixOptions())));
                }
                yield wrong;
            }
            case OrderLinesChallenge c -> List.of(new LineOrderAnswer(wrongOrder(c)));
            default -> throw new IllegalArgumentException(challenge.type().name());
        };
    }

    private static int correctIndex(List<ChoiceOption> options) {
        return IntStream.range(0, options.size()).filter(i -> options.get(i).isCorrect()).findFirst().orElseThrow();
    }

    private static int otherIndex(List<ChoiceOption> options) {
        return IntStream.range(0, options.size()).filter(i -> !options.get(i).isCorrect()).findFirst().orElseThrow();
    }

    /** The first rotation or reversal whose text sequence is neither the canonical nor an accepted order. */
    private static List<String> wrongOrder(OrderLinesChallenge challenge) {
        List<CodeLine> lines = challenge.getLines();
        List<String> canonical = lines.stream().map(CodeLine::getText).toList();
        List<List<String>> accepted = new ArrayList<>();
        accepted.add(canonical);
        for (String order : challenge.getAcceptedOrders()) {
            accepted.add(Arrays.stream(order.split(",")).map(Integer::valueOf).map(canonical::get).toList());
        }
        List<List<CodeLine>> candidates = new ArrayList<>();
        List<CodeLine> reversed = new ArrayList<>(lines);
        Collections.reverse(reversed);
        candidates.add(reversed);
        for (int shift = 1; shift < lines.size(); shift++) {
            List<CodeLine> rotated = new ArrayList<>(lines);
            Collections.rotate(rotated, shift);
            candidates.add(rotated);
        }
        return candidates.stream()
                .filter(candidate -> !accepted.contains(candidate.stream().map(CodeLine::getText).toList()))
                .findFirst()
                .map(candidate -> candidate.stream().map(CodeLine::getLineKey).toList())
                .orElseThrow();
    }
}
