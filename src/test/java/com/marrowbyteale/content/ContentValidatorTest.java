package com.marrowbyteale.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.marrowbyteale.common.error.FieldProblem;
import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.dto.ChallengeRequest;
import com.marrowbyteale.content.dto.ChallengeRequest.Option;
import com.marrowbyteale.content.dto.ChapterRequest;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The cross-field content rules of design §7.3 that annotations cannot express. */
class ContentValidatorTest {

    private final ContentValidator validator = new ContentValidator();

    static ChallengeRequest.MultipleChoice multipleChoice(List<Option> options) {
        return new ChallengeRequest.MultipleChoice(1L, 1, 1, Topic.BASICS, "Pick one.", "Because.", null, false, null,
                null, options);
    }

    static ChallengeRequest.WorkplaceScenario scenario(int difficulty, ScenarioTier... tiers) {
        List<ChallengeRequest.ScenarioOption> options = java.util.Arrays.stream(tiers)
                .map(t -> new ChallengeRequest.ScenarioOption("Do " + t, t, 1, 0, -1))
                .toList();
        return new ChallengeRequest.WorkplaceScenario(1L, 1, difficulty, Topic.OTHER, "What now?", "It depends.",
                null, false, null, options);
    }

    static ChallengeRequest.OrderLines orderLines(List<String> lines, List<String> orders) {
        return new ChallengeRequest.OrderLines(1L, 1, 2, Topic.BASICS, "Order them.", "Like this.", null, false, null,
                lines, orders);
    }

    private static List<String> fields(Runnable action) {
        try {
            action.run();
            return List.of();
        } catch (MarrowbyTealeException e) {
            assertThat(e.code()).isEqualTo(ProblemCode.VALIDATION_FAILED);
            return e.errors().stream().map(FieldProblem::field).toList();
        }
    }

    @Test
    void multipleChoiceNeedsExactlyOneCorrectOption() {
        assertThatCode(() -> validator.validateChallenge(multipleChoice(
                List.of(new Option("a", true), new Option("b", false))))).doesNotThrowAnyException();
        assertThat(fields(() -> validator.validateChallenge(multipleChoice(
                List.of(new Option("a", true), new Option("b", true)))))).containsExactly("options");
        assertThat(fields(() -> validator.validateChallenge(multipleChoice(
                List.of(new Option("a", false), new Option("b", false)))))).containsExactly("options");
    }

    @Test
    void spotTheBugLineMustBeInsideTheCode() {
        List<Option> fixes = List.of(new Option("fix", true), new Option("other", false));
        var inside = new ChallengeRequest.SpotTheBug(1L, 1, 1, Topic.BASICS, "Find it.", "There.", null, false, null,
                "a\nb\nc\n", 3, fixes);
        var outside = new ChallengeRequest.SpotTheBug(1L, 1, 1, Topic.BASICS, "Find it.", "There.", null, false, null,
                "a\nb\nc\n", 4, fixes);
        assertThatCode(() -> validator.validateChallenge(inside)).doesNotThrowAnyException();
        assertThat(fields(() -> validator.validateChallenge(outside))).containsExactly("buggyLine");
    }

    @Test
    void fillInTheBlankNeedsExactlyOneBlank() {
        var one = new ChallengeRequest.FillInTheBlank(1L, 1, 1, Topic.BASICS, "Fill it.", "So.", null, false, null,
                "int x = {{blank}};", List.of("1"));
        var two = new ChallengeRequest.FillInTheBlank(1L, 1, 1, Topic.BASICS, "Fill it.", "So.", null, false, null,
                "{{blank}} x = {{blank}};", List.of("1"));
        var none = new ChallengeRequest.FillInTheBlank(1L, 1, 1, Topic.BASICS, "Fill it.", "So.", null, false, null,
                "int x = 1;", List.of("1"));
        assertThatCode(() -> validator.validateChallenge(one)).doesNotThrowAnyException();
        assertThat(fields(() -> validator.validateChallenge(two))).containsExactly("codeTemplate");
        assertThat(fields(() -> validator.validateChallenge(none))).containsExactly("codeTemplate");
    }

    @Test
    void scenarioHasDifficultyOneAndExactlyOneBest() {
        assertThatCode(() -> validator.validateChallenge(scenario(1, ScenarioTier.BEST, ScenarioTier.POOR)))
                .doesNotThrowAnyException();
        assertThat(fields(() -> validator.validateChallenge(scenario(2, ScenarioTier.BEST, ScenarioTier.POOR))))
                .containsExactly("difficulty");
        assertThat(fields(() -> validator.validateChallenge(scenario(1, ScenarioTier.GOOD, ScenarioTier.POOR))))
                .containsExactly("options");
        assertThat(fields(() -> validator.validateChallenge(scenario(1, ScenarioTier.BEST, ScenarioTier.BEST))))
                .containsExactly("options");
    }

    @Test
    void acceptedOrdersArePermutationsWithANewTextSequence() {
        List<String> lines = List.of("a", "b", "c", "b");
        assertThatCode(() -> validator.validateChallenge(orderLines(lines, List.of("1,0,2,3"))))
                .doesNotThrowAnyException();
        assertThat(fields(() -> validator.validateChallenge(orderLines(lines, List.of("0,1,2"))))) // too short
                .containsExactly("acceptedOrders[0]");
        assertThat(fields(() -> validator.validateChallenge(orderLines(lines, List.of("0,0,1,2"))))) // repeat
                .containsExactly("acceptedOrders[0]");
        assertThat(fields(() -> validator.validateChallenge(orderLines(lines, List.of("0,3,2,1"))))) // same texts
                .containsExactly("acceptedOrders[0]");
        assertThat(fields(() -> validator.validateChallenge(orderLines(lines, List.of("1,0,2,3", "3,0,2,1")))))
                .containsExactly("acceptedOrders[1]");
    }

    @Test
    void chapterBuildingMustBeACampusBuilding() {
        var annex = new ChapterRequest("T", "t", "S", "annex", 1, ContentStatus.DRAFT);
        var moon = new ChapterRequest("T", "t", "S", "moon-base", 1, ContentStatus.DRAFT);
        assertThatCode(() -> validator.validateChapter(annex)).doesNotThrowAnyException();
        assertThatThrownBy(() -> validator.validateChapter(moon)).isInstanceOf(MarrowbyTealeException.class);
    }

    @Test
    void lineCountIgnoresOneTrailingLineBreak() {
        assertThat(ContentValidator.lineCount("a\nb")).isEqualTo(2);
        assertThat(ContentValidator.lineCount("a\nb\n")).isEqualTo(2);
        assertThat(ContentValidator.lineCount("a\n\nb")).isEqualTo(3);
    }
}
