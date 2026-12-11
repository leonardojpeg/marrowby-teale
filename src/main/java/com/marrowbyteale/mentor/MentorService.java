package com.marrowbyteale.mentor;

import com.marrowbyteale.common.error.FieldProblem;
import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.ChallengeRepository;
import com.marrowbyteale.content.ChallengeViewMapper;
import com.marrowbyteale.content.Lesson;
import com.marrowbyteale.learning.LessonState;
import com.marrowbyteale.learning.RoadmapService;
import com.marrowbyteale.learning.RoadmapService.SyllabusChapter;
import com.marrowbyteale.learning.Run;
import com.marrowbyteale.learning.RunItem;
import com.marrowbyteale.learning.RunItemRepository;
import com.marrowbyteale.learning.RunRepository;
import com.marrowbyteale.learning.RunStatus;
import com.marrowbyteale.mentor.dto.MentorMessageRequest;
import com.marrowbyteale.mentor.dto.MentorReply;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Ruth, the mentor (design §17.2, reduced to the slice: OpenAI or nothing, memory in the JVM only, no tools and no
 * daily quota). Access is checked and the first-try bonus given up in one short transaction; the model is called
 * with no transaction open, because a call can take seconds; a failed call gives the bonus back and answers
 * {@code 503 AI_UNAVAILABLE} with Ruth's in-character line (D196).
 */
@Service
public class MentorService {

    public static final String UNAVAILABLE_LINE =
            "Ruth is in a meeting. Gerald is available, if you want to talk it through with him.";
    public static final String UNAVAILABLE_NOTE = "AI tutor unavailable";
    static final int MAX_REPLY_CHARACTERS = 2_000;
    private static final long WARN_EVERY_MILLIS = Duration.ofMinutes(5).toMillis();
    private static final Logger log = LoggerFactory.getLogger(MentorService.class);

    /** What the model call needs, read under the run lock; {@code runId} is null for a question about the lesson. */
    private record Context(String systemText, Long runId, Long runItemId, boolean mentorUsedBefore) {
    }

    private final ObjectProvider<ChatModel> chatModels;
    @SuppressWarnings("removal")
    private final ChatMemory memory;
    private final MentorPrompt prompt;
    private final RunRepository runs;
    private final RunItemRepository runItems;
    private final ChallengeRepository challenges;
    private final RoadmapService roadmap;
    private final ChallengeViewMapper viewMapper;
    private final TransactionTemplate transactions;
    private final Object memoryLock = new Object();
    private final AtomicLong lastWarning = new AtomicLong();

    @SuppressWarnings("removal")
    public MentorService(ObjectProvider<ChatModel> chatModels, ChatMemory memory, MentorPrompt prompt,
            RunRepository runs, RunItemRepository runItems, ChallengeRepository challenges, RoadmapService roadmap,
            ChallengeViewMapper viewMapper, TransactionTemplate transactions) {
        this.chatModels = chatModels;
        this.memory = memory;
        this.prompt = prompt;
        this.runs = runs;
        this.runItems = runItems;
        this.challenges = challenges;
        this.roadmap = roadmap;
        this.viewMapper = viewMapper;
        this.transactions = transactions;
    }

    @SuppressWarnings("removal")
    public MentorReply reply(long playerId, long lessonId, MentorMessageRequest request) {
        ChatModel model = chatModels.getIfAvailable();
        // Only the id is read here, outside the transaction, so the transaction below can start with the run lock.
        Long openRunId = request.challengeId() == null ? null
                : runs.findFirstByPlayerIdAndLessonIdAndStatusOrderByIdDesc(playerId, lessonId, RunStatus.IN_PROGRESS)
                        .map(Run::getId)
                        .orElse(null);
        // Access is checked even without a model, so a locked lesson is a 403 whether or not the AI is up.
        Context context = transactions.execute(status -> prepare(playerId, lessonId, request.challengeId(),
                openRunId, model != null));
        if (model == null) {
            throw unavailable();
        }
        String conversation = "p" + playerId + "-l" + lessonId;
        String reply;
        try {
            List<Message> messages = new ArrayList<>();
            messages.add(new SystemMessage(context.systemText()));
            messages.addAll(memory.get(conversation));
            messages.add(new UserMessage(request.text()));
            reply = text(model.call(new Prompt(messages)));
        } catch (RuntimeException e) {
            warn(e);
            if (context.runItemId() != null && !context.mentorUsedBefore()) {
                transactions.executeWithoutResult(status -> giveBonusBack(playerId, context));
            }
            throw unavailable();
        }
        if (reply.length() > MAX_REPLY_CHARACTERS) {
            reply = reply.substring(0, MAX_REPLY_CHARACTERS) + " …";
        }
        // MessageWindowChatMemory.add reads the window and writes it back; one lock keeps two replies from racing.
        synchronized (memoryLock) {
            memory.add(conversation, List.of(new UserMessage(request.text()), new AssistantMessage(reply)));
        }
        return new MentorReply(reply);
    }

    private Context prepare(long playerId, long lessonId, Long challengeId, Long openRunId, boolean giveUpBonus) {
        if (challengeId == null) {
            return new Context(prompt.system(availableLesson(playerId, lessonId), null), null, null, false);
        }
        // Lock order of §3.3: the run first, by its primary key as the answer path does, so a message and an answer run
        // one by one. The lock is the transaction's first statement: InnoDB takes the REPEATABLE READ snapshot at the
        // first plain read, so the item reads below see an answer that committed while this waited for the lock.
        Run run = Optional.ofNullable(openRunId)
                .flatMap(id -> runs.findByIdAndPlayerIdForUpdate(id, playerId))
                .filter(Run::isOpen)
                .orElseThrow(() -> notCurrent(lessonId, challengeId));
        RunItem item = runItems.findByRunIdOrderByPosition(run.getId()).stream()
                .filter(i -> !i.isAnswered())
                .findFirst()
                .filter(i -> i.getChallenge().getId().equals(challengeId))
                .orElseThrow(() -> notCurrent(lessonId, challengeId));
        boolean usedBefore = giveUpBonus ? item.markMentorUsed() : item.isMentorUsed();
        String system = prompt.system(run.getLesson(), viewMapper.toView(item.getChallenge(), run.getShuffleSeed()));
        return new Context(system, run.getId(), item.getId(), usedBefore);
    }

    private Lesson availableLesson(long playerId, long lessonId) {
        List<SyllabusChapter> syllabus = roadmap.publishedSyllabus();
        Lesson lesson = syllabus.stream().flatMap(entry -> entry.lessons().stream())
                .filter(l -> l.getId() == lessonId)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("No such lesson."));
        if (roadmap.states(playerId, syllabus).get(lessonId) == LessonState.LOCKED) {
            throw new MarrowbyTealeException(ProblemCode.LESSON_LOCKED,
                    "Finish the lessons before this one to unlock it.");
        }
        return lesson;
    }

    /** 400 when the challenge belongs to another lesson, otherwise the same 404 as for someone else's run. */
    private MarrowbyTealeException notCurrent(long lessonId, long challengeId) {
        boolean otherLesson = challenges.findById(challengeId)
                .map(c -> c.getLesson().getId() != lessonId)
                .orElse(false);
        if (otherLesson) {
            return new MarrowbyTealeException(ProblemCode.VALIDATION_FAILED, "The request is not valid.",
                    List.of(new FieldProblem("challengeId", "Belongs to another lesson.")));
        }
        return new NotFoundException("This is not the current challenge of your open run of this lesson.");
    }

    private void giveBonusBack(long playerId, Context context) {
        runs.findByIdAndPlayerIdForUpdate(context.runId(), playerId)
                .flatMap(run -> runItems.findById(context.runItemId()))
                .ifPresent(RunItem::undoMentorUsed);
    }

    private static String text(ChatResponse response) {
        String text = response == null || response.getResult() == null || response.getResult().getOutput() == null
                ? null
                : response.getResult().getOutput().getText();
        if (text == null || text.isBlank()) {
            throw new IllegalStateException("The model returned no text.");
        }
        return text.strip();
    }

    private static MarrowbyTealeException unavailable() {
        return new MarrowbyTealeException(ProblemCode.AI_UNAVAILABLE, UNAVAILABLE_LINE, List.of(),
                Map.of("note", UNAVAILABLE_NOTE));
    }

    /** At most one warning per 5 minutes (§17.2 step 4), so a model that is down does not flood the log. */
    private void warn(RuntimeException e) {
        long now = System.currentTimeMillis();
        long last = lastWarning.get();
        if (now - last >= WARN_EVERY_MILLIS && lastWarning.compareAndSet(last, now)) {
            log.warn("The AI model gave no reply: {}", e.toString());
        }
    }
}
