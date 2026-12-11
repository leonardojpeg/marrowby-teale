package com.marrowbyteale.content;

import com.marrowbyteale.common.GameClock;
import com.marrowbyteale.common.error.ConflictException;
import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.dto.ChallengeAdminView;
import com.marrowbyteale.content.dto.ChallengeRequest;
import com.marrowbyteale.learning.AttemptRepository;
import com.marrowbyteale.learning.RunItemRepository;
import java.util.List;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Admin CRUD for challenges (design §19.2). The admin view includes answer keys; it never reaches players. */
@Service
public class ChallengeAdminService {

    private final ChallengeRepository challenges;
    private final LessonRepository lessons;
    private final ContentValidator validator;
    private final ContentAssembler assembler;
    private final AttemptRepository attempts;
    private final RunItemRepository runItems;
    private final GameClock clock;

    public ChallengeAdminService(ChallengeRepository challenges, LessonRepository lessons, ContentValidator validator,
            ContentAssembler assembler, AttemptRepository attempts, RunItemRepository runItems, GameClock clock) {
        this.challenges = challenges;
        this.lessons = lessons;
        this.validator = validator;
        this.assembler = assembler;
        this.attempts = attempts;
        this.runItems = runItems;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<ChallengeAdminView> list(Long lessonId, ChallengeType type) {
        List<Challenge> found = lessonId == null ? challenges.findAllInOrder()
                : challenges.findByLessonIdOrderByPosition(lessonId);
        return found.stream()
                .map(assembler::toAdminView)
                .filter(view -> type == null || view.type() == type)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChallengeAdminView get(long id) {
        return assembler.toAdminView(find(id));
    }

    @Transactional
    public ChallengeAdminView create(ChallengeRequest request) {
        Lesson lesson = lesson(request.lessonId());
        validator.validateChallenge(request);
        checkPosition(null, request);
        Challenge challenge = assembler.newChallenge(request);
        assembler.apply(request, challenge, lesson, clock.now());
        return assembler.toAdminView(challenges.save(challenge));
    }

    /**
     * Replaces a challenge of the same type. {@code contentVersion} goes up when anything except the position or
     * the hint changes, so an answer prepared against the old content can be refused later (design §9.5).
     */
    @Transactional
    public ChallengeAdminView update(long id, ChallengeRequest request) {
        Challenge challenge = (Challenge) Hibernate.unproxy(find(id));
        if (challenge.type() != request.challengeType()) {
            throw new MarrowbyTealeException(ProblemCode.TYPE_CHANGE_NOT_ALLOWED,
                    "A challenge keeps its type; create a new challenge instead.");
        }
        Lesson lesson = lesson(request.lessonId());
        validator.validateChallenge(request);
        checkPosition(id, request);
        ChallengeAdminView before = gradedPart(assembler.toAdminView(challenge));
        assembler.apply(request, challenge, lesson, clock.now());
        if (!before.equals(gradedPart(assembler.toAdminView(challenge)))) {
            challenge.bumpContentVersion();
        }
        return assembler.toAdminView(challenge);
    }

    /** Deletes the challenge, or archives it when a run or an attempt points at it (design §19.2). */
    @Transactional
    public void delete(long id) {
        Challenge challenge = find(id);
        if (runItems.existsByChallengeId(id) || attempts.existsByChallengeId(id)) {
            challenge.archive(clock.now());
            return;
        }
        challenges.delete(challenge);
    }

    private Challenge find(long id) {
        return challenges.findById(id).orElseThrow(() -> new NotFoundException("No such challenge."));
    }

    private Lesson lesson(long lessonId) {
        return lessons.findById(lessonId).orElseThrow(() -> new NotFoundException("No such lesson."));
    }

    private void checkPosition(Long selfId, ChallengeRequest request) {
        challenges.findByLessonIdAndPosition(request.lessonId(), request.position())
                .filter(other -> !other.getId().equals(selfId))
                .ifPresent(other -> {
                    throw new ConflictException(ProblemCode.POSITION_TAKEN, "position",
                            "Another challenge of this lesson has this position.");
                });
    }

    /** The view without the fields whose change does not affect what a player sees or how answers are graded. */
    private static ChallengeAdminView gradedPart(ChallengeAdminView v) {
        return new ChallengeAdminView(v.id(), v.type(), v.lessonId(), null, v.difficulty(), v.topic(), v.prompt(),
                v.explanation(), null, v.beyondNotes(), v.sourceRef(), v.archived(), 0, null, v.code(),
                v.expectedOutput(), v.buggyLine(), v.codeTemplate(), v.options(), v.fixOptions(), v.acceptedAnswers(),
                v.lines(), v.acceptedOrders(), v.scenarioOptions());
    }
}
