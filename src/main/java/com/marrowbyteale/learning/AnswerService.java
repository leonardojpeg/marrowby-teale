package com.marrowbyteale.learning;

import com.marrowbyteale.common.GameClock;
import com.marrowbyteale.common.RandomSource;
import com.marrowbyteale.common.config.EconomyProperties;
import com.marrowbyteale.common.error.ConflictException;
import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.Challenge;
import com.marrowbyteale.content.ChallengeViewMapper;
import com.marrowbyteale.content.ChoiceOption;
import com.marrowbyteale.content.CodeLine;
import com.marrowbyteale.content.FillInTheBlankChallenge;
import com.marrowbyteale.content.MultipleChoiceChallenge;
import com.marrowbyteale.content.OrderLinesChallenge;
import com.marrowbyteale.content.PredictOutputChallenge;
import com.marrowbyteale.content.ScenarioOption;
import com.marrowbyteale.content.ScenarioTier;
import com.marrowbyteale.content.SpotTheBugChallenge;
import com.marrowbyteale.content.WorkplaceScenarioChallenge;
import com.marrowbyteale.economy.Material;
import com.marrowbyteale.economy.WalletService;
import com.marrowbyteale.learning.RoadmapService.SyllabusChapter;
import com.marrowbyteale.learning.dto.AnswerRequest;
import com.marrowbyteale.learning.dto.AnswerRequest.Payload;
import com.marrowbyteale.learning.dto.AnswerResult;
import com.marrowbyteale.learning.dto.AnswerResult.CorrectAnswer;
import com.marrowbyteale.learning.grading.Answer;
import com.marrowbyteale.learning.grading.Answer.BugAnswer;
import com.marrowbyteale.learning.grading.Answer.LineOrderAnswer;
import com.marrowbyteale.learning.grading.Answer.OptionAnswer;
import com.marrowbyteale.learning.grading.Answer.TextAnswer;
import com.marrowbyteale.learning.grading.AnswerGrader;
import com.marrowbyteale.learning.grading.GraderRegistry;
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.PlayerProfileRepository;
import com.marrowbyteale.player.dto.WalletView;
import com.marrowbyteale.progression.LevelCurve;
import com.marrowbyteale.progression.XpCalculator;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Grades an answer and pays for it in one transaction (design §9.5 steps 1–3, 6 and 7): the run is locked first,
 * then the profile, in the order of §3.3. The outcome is decided here from the stored answer keys; the browser only
 * ever sends what the player chose, in the positions of the view it was shown.
 */
@Service
public class AnswerService {

    private static final int PASS_MARK_PERCENT = 80;

    /** A graded answer: {@code correct} is {@code null} for a scenario, {@code stored} is what the attempt keeps. */
    private record Graded(Boolean correct, Object stored, ScenarioOption scenario, CorrectAnswer correctAnswer) {
    }

    private final RunRepository runs;
    private final RunItemRepository runItems;
    private final AttemptRepository attempts;
    private final LessonProgressRepository progress;
    private final PlayerProfileRepository profiles;
    private final RoadmapService roadmap;
    private final ChallengeViewMapper viewMapper;
    private final GraderRegistry graders;
    private final WalletService walletService;
    private final EconomyProperties economy;
    private final RandomSource random;
    private final GameClock clock;
    private final JsonMapper json;

    public AnswerService(RunRepository runs, RunItemRepository runItems, AttemptRepository attempts,
            LessonProgressRepository progress, PlayerProfileRepository profiles, RoadmapService roadmap,
            ChallengeViewMapper viewMapper, GraderRegistry graders, WalletService walletService,
            EconomyProperties economy, RandomSource random, GameClock clock, JsonMapper json) {
        this.runs = runs;
        this.runItems = runItems;
        this.attempts = attempts;
        this.progress = progress;
        this.profiles = profiles;
        this.roadmap = roadmap;
        this.viewMapper = viewMapper;
        this.graders = graders;
        this.walletService = walletService;
        this.economy = economy;
        this.random = random;
        this.clock = clock;
        this.json = json;
    }

    @Transactional
    public AnswerResult submit(long playerId, long runId, AnswerRequest request) {
        Run run = runs.findByIdAndPlayerIdForUpdate(runId, playerId)
                .orElseThrow(() -> new NotFoundException("No such run."));
        PlayerProfile profile = profiles.findByIdForUpdate(playerId)
                .orElseThrow(() -> new NotFoundException("No player profile."));
        List<RunItem> items = runItems.findByRunIdOrderByPosition(runId);
        RunItem item = currentItem(items, request.challengeId());
        Challenge challenge = ChallengeViewMapper.unproxy(item.getChallenge());
        if (challenge.getContentVersion() != request.contentVersion()) {
            throw new MarrowbyTealeException(ProblemCode.CHALLENGE_CHANGED,
                    "This challenge was just updated. Read it again and answer.", List.of(),
                    Map.of("current", viewMapper.toView(challenge, run.getShuffleSeed())));
        }
        Graded graded = grade(challenge, run.getShuffleSeed(), request.answer());
        Instant now = clock.now();

        boolean firstTry = !attempts.existsByPlayerIdAndChallengeId(playerId, challenge.getId());
        boolean repeat = challenge.isGradable()
                ? attempts.existsByPlayerIdAndChallengeIdAndCorrectTrueAndRunIdNot(playerId, challenge.getId(), runId)
                : attempts.existsByPlayerIdAndChallengeIdAndRunIdNot(playerId, challenge.getId(), runId);
        boolean reducedRate = run.getMode() == RunMode.REPLAY || repeat;
        int xp = xp(challenge, graded, firstTry, item.isMentorUsed(), reducedRate);

        int levelBefore = profile.getLevel();
        int levelAfter = LevelCurve.levelFor(profile.getTotalXp() + xp);
        profile.gainXp(xp, levelAfter);
        long levelStoryPoints = 0;
        for (int reached = levelBefore + 1; reached <= levelAfter; reached++) {
            levelStoryPoints += economy.storyPointsPerLevelReached() * reached;
        }
        long storyPoints = levelStoryPoints;
        List<String> sources = new ArrayList<>();
        if (levelStoryPoints > 0) {
            sources.add("LEVEL_REACHED");
        }
        AnswerResult.ReputationChange reputation = null;
        if (graded.scenario() != null && firstTry) {
            // Only the first answer to a scenario moves reputation (§10.6, Q3); replays award XP only.
            ScenarioOption chosen = graded.scenario();
            profile.getReputation().apply(chosen.getSecurityDelta(), chosen.getOperationsDelta(),
                    chosen.getManagementDelta());
            reputation = new AnswerResult.ReputationChange(chosen.getSecurityDelta(), chosen.getOperationsDelta(),
                    chosen.getManagementDelta());
            if (economy.scenarioFirstAnswerStoryPoints() > 0) {
                storyPoints += economy.scenarioFirstAnswerStoryPoints();
                sources.add("SCENARIO");
            }
        }

        item.recordFirstAnswer(graded.correct() == null || graded.correct());
        run.touch(now);
        attempts.save(new Attempt(run, challenge,
                run.getMode() == RunMode.REPLAY ? AttemptContext.REPLAY : AttemptContext.LESSON,
                json.writeValueAsString(graded.stored()), graded.correct(), firstTry, xp, now));

        int beans = 0;
        List<Long> unlocked = List.of();
        if (items.stream().allMatch(RunItem::isAnswered)) {
            Finish finish = finish(run, profile, items, now);
            unlocked = finish.unlocked();
            if (finish.firstPass()) {
                // Replays pay no pass rewards in the slice (the 25% replay rule of §11.2 is Future Work).
                storyPoints += economy.lessonPassStoryPoints();
                beans = economy.lessonPassCoffeeBeans()
                        + (random.nextInt(2) == 0 ? economy.lessonPassBonusCoffeeBeans() : 0);
                sources.add("LESSON_PASSED");
            }
        }
        walletService.creditStoryPoints(profile, storyPoints);
        if (beans > 0) {
            walletService.creditMaterial(profile, Material.COFFEE_BEAN, beans);
        }

        int answered = (int) items.stream().filter(RunItem::isAnswered).count();
        int base = graded.correct() == null ? xp : baseXp(challenge, graded);
        return new AnswerResult(graded.correct(), challenge.getExplanation(), graded.correctAnswer(),
                new AnswerResult.Xp(xp, base,
                        xp > 0 && firstTry && !item.isMentorUsed() && !reducedRate && challenge.isGradable(),
                        reducedRate && xp > 0),
                new AnswerResult.Level(levelBefore, levelAfter, LevelCurve.titleFor(levelAfter), levelStoryPoints,
                        (levelBefore - 1) / 5 != (levelAfter - 1) / 5),
                new AnswerResult.StoryPoints(storyPoints, profile.getWallet().getStoryPoints(), sources),
                new AnswerResult.Materials(beans, 0, 0, WalletView.of(profile.getWallet())),
                reputation,
                new AnswerResult.RunProgress(answered, items.size(), run.getStatus(), run.getScorePercent(),
                        run.getPassed(), unlocked));
    }

    private static RunItem currentItem(List<RunItem> items, long challengeId) {
        RunItem current = items.stream().filter(i -> !i.isAnswered()).findFirst().orElse(null);
        if (current != null && current.getChallenge().getId() == challengeId) {
            return current;
        }
        boolean answeredBefore = items.stream()
                .anyMatch(i -> i.isAnswered() && i.getChallenge().getId() == challengeId);
        if (answeredBefore) {
            throw new ConflictException(ProblemCode.ALREADY_ANSWERED, "challengeId",
                    "This challenge is already answered in this run.");
        }
        throw new ConflictException(ProblemCode.NOT_CURRENT_CHALLENGE, "challengeId",
                "This is not the run's current challenge.");
    }

    private record Finish(boolean firstPass, List<Long> unlocked) {
    }

    /**
     * Score and pass mark at the end of the run (§9.5 step 6, §9.7). The pass decision is
     * {@code 100 × correctFirst ≥ 80 × gradableCount} in integers, so no rounding can lift 79.5% to a pass. A first
     * pass marks the lesson passed and unlocks alchemy (Requirement 20.2); the caller pays its rewards.
     */
    private Finish finish(Run run, PlayerProfile profile, List<RunItem> items, Instant now) {
        List<RunItem> gradable = items.stream()
                .filter(i -> ChallengeViewMapper.unproxy(i.getChallenge()).isGradable())
                .toList();
        long correctFirst = gradable.stream().filter(i -> Boolean.TRUE.equals(i.getFirstAnswerCorrect())).count();
        int gradableCount = gradable.size();
        boolean passed = gradableCount == 0 || 100 * correctFirst >= (long) PASS_MARK_PERCENT * gradableCount;
        int score = gradableCount == 0 ? 100 : (int) (100 * correctFirst / gradableCount);
        run.complete(score, passed);

        long lessonId = run.getLesson().getId();
        LessonProgress lessonProgress = progress.findByPlayerIdAndLessonId(profile.getId(), lessonId)
                .orElseGet(() -> progress.save(new LessonProgress(profile, run.getLesson())));
        lessonProgress.recordScore(score);
        if (!passed || lessonProgress.isPassed()) {
            return new Finish(false, List.of());
        }
        List<SyllabusChapter> syllabus = roadmap.publishedSyllabus();
        Set<Long> passedBefore = new HashSet<>(progress.findPassedLessonIds(profile.getId()));
        Map<Long, LessonState> before = RoadmapService.states(syllabus, passedBefore, Set.of());
        lessonProgress.markPassed(now);
        profile.unlockAlchemy();
        Set<Long> passedAfter = new HashSet<>(passedBefore);
        passedAfter.add(lessonId);
        Map<Long, LessonState> after = RoadmapService.states(syllabus, passedAfter, Set.of());
        List<Long> unlocked = new ArrayList<>();
        after.forEach((id, state) -> {
            if (state == LessonState.AVAILABLE && before.get(id) == LessonState.LOCKED) {
                unlocked.add(id);
            }
        });
        return new Finish(true, unlocked);
    }

    private int xp(Challenge challenge, Graded graded, boolean firstTry, boolean mentorUsed, boolean reducedRate) {
        if (graded.scenario() != null) {
            return XpCalculator.forScenario(graded.scenario().getTier(), reducedRate);
        }
        if (!Boolean.TRUE.equals(graded.correct())) {
            return 0;
        }
        return XpCalculator.forCorrectAnswer(challenge.getDifficulty(), firstTry, false, mentorUsed, reducedRate);
    }

    private static int baseXp(Challenge challenge, Graded graded) {
        return Boolean.TRUE.equals(graded.correct()) ? 10 * challenge.getDifficulty() : 0;
    }

    /** Maps the displayed answer back to stored terms (§9.3), grades it and builds the correct answer to show. */
    private Graded grade(Challenge challenge, long seed, Payload payload) {
        return switch (challenge) {
            case MultipleChoiceChallenge mc -> {
                int optionId = only(payload, "optionId", payload.optionId());
                int stored = viewMapper.storedOptionIndex(mc, seed, optionId);
                if (stored < 0) {
                    throw AnswerGrader.mismatch("No such option.");
                }
                Answer answer = new OptionAnswer(stored);
                int correctIndex = IntStream.range(0, mc.getOptions().size())
                        .filter(i -> mc.getOptions().get(i).isCorrect()).findFirst().orElseThrow();
                yield new Graded(graders.isCorrect(mc, answer), answer, null, new CorrectAnswer(
                        viewMapper.displayedOptionId(mc, seed, correctIndex), null, null, null, null));
            }
            case WorkplaceScenarioChallenge ws -> {
                int optionId = only(payload, "optionId", payload.optionId());
                int stored = viewMapper.storedOptionIndex(ws, seed, optionId);
                if (stored < 0) {
                    throw AnswerGrader.mismatch("No such option.");
                }
                List<ScenarioOption> options = ws.getOptions();
                int best = IntStream.range(0, options.size())
                        .filter(i -> options.get(i).getTier() == ScenarioTier.BEST).findFirst().orElseThrow();
                yield new Graded(null, new OptionAnswer(stored), options.get(stored), new CorrectAnswer(
                        viewMapper.displayedOptionId(ws, seed, best), null, null, null, null));
            }
            case PredictOutputChallenge po -> {
                String text = only(payload, "text", payload.text());
                Answer answer = new TextAnswer(text);
                yield new Graded(graders.isCorrect(po, answer), answer, null,
                        new CorrectAnswer(null, po.getExpectedOutput(), null, null, null));
            }
            case FillInTheBlankChallenge fb -> {
                String text = only(payload, "text", payload.text());
                if (text.length() > 200) {
                    throw AnswerGrader.mismatch("A blank holds at most 200 characters.");
                }
                Answer answer = new TextAnswer(text);
                yield new Graded(graders.isCorrect(fb, answer), answer, null,
                        new CorrectAnswer(null, fb.getAcceptedAnswers().getFirst(), null, null, null));
            }
            case SpotTheBugChallenge sb -> {
                if (payload.lineNumber() == null || payload.fixOptionId() == null || payload.optionId() != null
                        || payload.text() != null || payload.lineKeys() != null) {
                    throw AnswerGrader.mismatch("This challenge expects {lineNumber, fixOptionId}.");
                }
                int storedFix = viewMapper.storedFixIndex(sb, seed, payload.fixOptionId());
                if (storedFix < 0) {
                    throw AnswerGrader.mismatch("No such fix.");
                }
                Answer answer = new BugAnswer(payload.lineNumber(), storedFix);
                List<ChoiceOption> fixes = sb.getFixOptions();
                int correctFix = IntStream.range(0, fixes.size()).filter(i -> fixes.get(i).isCorrect())
                        .findFirst().orElseThrow();
                yield new Graded(graders.isCorrect(sb, answer), answer, null, new CorrectAnswer(null, null,
                        sb.getBuggyLine(), viewMapper.displayedFixId(sb, seed, correctFix), null));
            }
            case OrderLinesChallenge ol -> {
                List<String> keys = only(payload, "lineKeys", payload.lineKeys());
                Answer answer = new LineOrderAnswer(List.copyOf(keys));
                yield new Graded(graders.isCorrect(ol, answer), answer, null, new CorrectAnswer(null, null, null,
                        null, ol.getLines().stream().map(CodeLine::getLineKey).toList()));
            }
            default -> throw new IllegalArgumentException("Unknown challenge type " + challenge.type());
        };
    }

    /** The one field this challenge type expects; any other field, or none, is a 400 {@code ANSWER_SHAPE_MISMATCH}. */
    private static <T> T only(Payload payload, String field, T value) {
        int present = (payload.optionId() != null ? 1 : 0) + (payload.text() != null ? 1 : 0)
                + (payload.lineNumber() != null ? 1 : 0) + (payload.fixOptionId() != null ? 1 : 0)
                + (payload.lineKeys() != null ? 1 : 0);
        if (value == null || present != 1) {
            throw AnswerGrader.mismatch("This challenge expects {" + field + "}.");
        }
        return value;
    }
}
