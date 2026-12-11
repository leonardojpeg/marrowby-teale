package com.marrowbyteale.content;

import com.marrowbyteale.common.RandomSource;
import com.marrowbyteale.content.dto.ChallengeAdminView;
import com.marrowbyteale.content.dto.ChallengeAdminView.LineView;
import com.marrowbyteale.content.dto.ChallengeAdminView.OptionView;
import com.marrowbyteale.content.dto.ChallengeAdminView.ScenarioOptionView;
import com.marrowbyteale.content.dto.ChallengeRequest;
import java.time.Instant;
import java.util.List;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

/** Turns admin challenge requests into entities and entities into the admin view; no rules live here. */
@Component
public class ContentAssembler {

    private static final String KEY_ALPHABET = "abcdefghijkmnpqrstuvwxyz23456789";
    private static final int KEY_LENGTH = 8;

    private final RandomSource randomSource;

    public ContentAssembler(RandomSource randomSource) {
        this.randomSource = randomSource;
    }

    public Challenge newChallenge(ChallengeRequest request) {
        return switch (request) {
            case ChallengeRequest.MultipleChoice r -> new MultipleChoiceChallenge();
            case ChallengeRequest.PredictOutput r -> new PredictOutputChallenge();
            case ChallengeRequest.SpotTheBug r -> new SpotTheBugChallenge();
            case ChallengeRequest.FillInTheBlank r -> new FillInTheBlankChallenge();
            case ChallengeRequest.OrderLines r -> new OrderLinesChallenge();
            case ChallengeRequest.WorkplaceScenario r -> new WorkplaceScenarioChallenge();
        };
    }

    /** Copies every request field onto {@code target}, which must be of the request's type. */
    public void apply(ChallengeRequest request, Challenge target, Lesson lesson, Instant now) {
        target.updateCommon(lesson, request.position(), request.difficulty(), request.topic(), request.prompt(),
                request.explanation(), blankToNull(request.hint()), Boolean.TRUE.equals(request.beyondNotes()),
                blankToNull(request.sourceRef()), now);
        switch (request) {
            case ChallengeRequest.MultipleChoice r ->
                    ((MultipleChoiceChallenge) target).replaceContent(blankToNull(r.code()), choiceOptions(r.options()));
            case ChallengeRequest.PredictOutput r ->
                    ((PredictOutputChallenge) target).replaceContent(r.code(), r.expectedOutput());
            case ChallengeRequest.SpotTheBug r ->
                    ((SpotTheBugChallenge) target).replaceContent(r.code(), r.buggyLine(), choiceOptions(r.fixOptions()));
            case ChallengeRequest.FillInTheBlank r ->
                    ((FillInTheBlankChallenge) target).replaceContent(r.codeTemplate(), r.acceptedAnswers());
            case ChallengeRequest.OrderLines r -> {
                OrderLinesChallenge challenge = (OrderLinesChallenge) target;
                challenge.replaceContent(linesFor(challenge, r.lines()), r.acceptedOrders());
            }
            case ChallengeRequest.WorkplaceScenario r ->
                    ((WorkplaceScenarioChallenge) target).replaceContent(r.options().stream()
                            .map(o -> new ScenarioOption(o.text(), o.tier(), o.securityDelta(), o.operationsDelta(),
                                    o.managementDelta()))
                            .toList());
        }
    }

    public ChallengeAdminView toAdminView(Challenge proxyOrEntity) {
        Challenge challenge = (Challenge) Hibernate.unproxy(proxyOrEntity);
        String code = null;
        String expectedOutput = null;
        Integer buggyLine = null;
        String codeTemplate = null;
        List<OptionView> options = null;
        List<OptionView> fixOptions = null;
        List<String> acceptedAnswers = null;
        List<LineView> lines = null;
        List<String> acceptedOrders = null;
        List<ScenarioOptionView> scenarioOptions = null;
        switch (challenge) {
            case MultipleChoiceChallenge c -> {
                code = c.getCode();
                options = optionViews(c.getOptions());
            }
            case PredictOutputChallenge c -> {
                code = c.getCode();
                expectedOutput = c.getExpectedOutput();
            }
            case SpotTheBugChallenge c -> {
                code = c.getCode();
                buggyLine = c.getBuggyLine();
                fixOptions = optionViews(c.getFixOptions());
            }
            case FillInTheBlankChallenge c -> {
                codeTemplate = c.getCodeTemplate();
                acceptedAnswers = c.getAcceptedAnswers();
            }
            case OrderLinesChallenge c -> {
                lines = c.getLines().stream().map(l -> new LineView(l.getLineKey(), l.getText())).toList();
                acceptedOrders = c.getAcceptedOrders();
            }
            case WorkplaceScenarioChallenge c -> scenarioOptions = c.getOptions().stream()
                    .map(o -> new ScenarioOptionView(o.getText(), o.getTier(), o.getSecurityDelta(),
                            o.getOperationsDelta(), o.getManagementDelta()))
                    .toList();
            default -> throw new IllegalStateException("Unknown challenge type " + challenge.getClass());
        }
        Long lessonId = challenge.getLesson() == null ? null : challenge.getLesson().getId();
        return new ChallengeAdminView(challenge.getId(), challenge.type(), lessonId, challenge.getPosition(),
                challenge.getDifficulty(), challenge.getTopic(), challenge.getPrompt(), challenge.getExplanation(),
                challenge.getHint(), challenge.isBeyondNotes(), challenge.getSourceRef(), challenge.isArchived(),
                challenge.getContentVersion(), challenge.getUpdatedAt(), code, expectedOutput, buggyLine, codeTemplate,
                options, fixOptions, acceptedAnswers, lines, acceptedOrders, scenarioOptions);
    }

    /** Keeps the stored keys when the line texts are unchanged, so an edit elsewhere does not reshuffle them. */
    private List<CodeLine> linesFor(OrderLinesChallenge challenge, List<String> texts) {
        List<CodeLine> current = challenge.getLines();
        if (current.stream().map(CodeLine::getText).toList().equals(texts)) {
            return current;
        }
        return texts.stream().map(text -> new CodeLine(randomKey(), text)).toList();
    }

    private String randomKey() {
        StringBuilder key = new StringBuilder(KEY_LENGTH);
        for (int i = 0; i < KEY_LENGTH; i++) {
            key.append(KEY_ALPHABET.charAt(randomSource.nextInt(KEY_ALPHABET.length())));
        }
        return key.toString();
    }

    private static List<ChoiceOption> choiceOptions(List<ChallengeRequest.Option> options) {
        return options.stream().map(o -> new ChoiceOption(o.text(), o.correct())).toList();
    }

    private static List<OptionView> optionViews(List<ChoiceOption> options) {
        return options.stream().map(o -> new OptionView(o.getText(), o.isCorrect())).toList();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
