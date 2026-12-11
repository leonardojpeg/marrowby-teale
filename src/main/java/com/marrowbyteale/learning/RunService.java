package com.marrowbyteale.learning;

import com.marrowbyteale.common.GameClock;
import com.marrowbyteale.common.RandomSource;
import com.marrowbyteale.common.error.ConflictException;
import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.Challenge;
import com.marrowbyteale.content.ChallengeRepository;
import com.marrowbyteale.content.ChallengeViewMapper;
import com.marrowbyteale.content.Lesson;
import com.marrowbyteale.learning.RoadmapService.SyllabusChapter;
import com.marrowbyteale.learning.dto.RunResponse;
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.PlayerProfileRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Starting and reading runs (design §9.2, without test-out, practice rounds or expiry). */
@Service
public class RunService {

    /** A started or resumed run; {@code created} decides between 201 and 200. */
    public record StartedRun(RunResponse run, boolean created) {
    }

    private final PlayerProfileRepository profiles;
    private final RoadmapService roadmap;
    private final RunRepository runs;
    private final RunItemRepository runItems;
    private final ChallengeRepository challenges;
    private final LessonProgressRepository progress;
    private final ChallengeViewMapper viewMapper;
    private final RandomSource random;
    private final GameClock clock;

    public RunService(PlayerProfileRepository profiles, RoadmapService roadmap, RunRepository runs,
            RunItemRepository runItems, ChallengeRepository challenges, LessonProgressRepository progress,
            ChallengeViewMapper viewMapper, RandomSource random, GameClock clock) {
        this.profiles = profiles;
        this.roadmap = roadmap;
        this.runs = runs;
        this.runItems = runItems;
        this.challenges = challenges;
        this.progress = progress;
        this.viewMapper = viewMapper;
        this.random = random;
        this.clock = clock;
    }

    /**
     * Locks the profile before any plain read (§9.2 step 0), so two parallel starts of one lesson create one run.
     * An open run of the lesson is resumed; a locked lesson is a 403; a passed lesson starts a {@code REPLAY}.
     */
    @Transactional
    public StartedRun start(long playerId, long lessonId) {
        PlayerProfile profile = profiles.findByIdForUpdate(playerId)
                .orElseThrow(() -> new NotFoundException("No player profile."));
        List<SyllabusChapter> syllabus = roadmap.publishedSyllabus();
        Lesson lesson = syllabus.stream().flatMap(entry -> entry.lessons().stream())
                .filter(l -> l.getId() == lessonId)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("No such lesson."));
        Optional<Run> open = runs.findFirstByPlayerIdAndLessonIdAndStatusOrderByIdDesc(playerId, lessonId,
                RunStatus.IN_PROGRESS);
        if (open.isPresent()) {
            return new StartedRun(view(open.get()), false);
        }
        LessonState state = roadmap.states(playerId, syllabus).get(lessonId);
        if (state == LessonState.LOCKED) {
            throw new MarrowbyTealeException(ProblemCode.LESSON_LOCKED,
                    "Finish the lessons before this one to unlock it.");
        }
        List<Challenge> snapshot = challenges.findByLessonIdOrderByPosition(lessonId).stream()
                .filter(c -> !c.isArchived() && c.getPosition() != null)
                .toList();
        if (snapshot.isEmpty()) {
            throw new ConflictException(ProblemCode.CONFLICT, null, "This lesson has no challenges yet.");
        }
        RunMode mode = state == LessonState.COMPLETED ? RunMode.REPLAY : RunMode.LESSON;
        Run run = runs.save(new Run(profile, lesson, mode, random.nextLong(), clock.today(), clock.now()));
        for (int i = 0; i < snapshot.size(); i++) {
            runItems.save(new RunItem(run, snapshot.get(i), i + 1));
        }
        // A lesson someone has played is archived rather than deleted by the admin routes (§19.2).
        if (progress.findByPlayerIdAndLessonId(playerId, lessonId).isEmpty()) {
            progress.save(new LessonProgress(profile, lesson));
        }
        return new StartedRun(view(run), true);
    }

    @Transactional(readOnly = true)
    public RunResponse get(long playerId, long runId) {
        return view(runs.findByIdAndPlayerId(runId, playerId)
                .orElseThrow(() -> new NotFoundException("No such run.")));
    }

    RunResponse view(Run run) {
        return view(run, runItems.findByRunIdOrderByPosition(run.getId()));
    }

    RunResponse view(Run run, List<RunItem> items) {
        int answered = (int) items.stream().filter(RunItem::isAnswered).count();
        var current = items.stream().filter(item -> !item.isAnswered()).findFirst()
                .map(item -> viewMapper.toView(item.getChallenge(), run.getShuffleSeed()))
                .orElse(null);
        Lesson lesson = run.getLesson();
        return new RunResponse(run.getId(), lesson.getId(), lesson.getTitle(), run.getMode(), run.getStatus(), answered,
                items.size(), run.getScorePercent(), run.getPassed(), current);
    }
}
