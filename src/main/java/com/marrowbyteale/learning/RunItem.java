package com.marrowbyteale.learning;

import com.marrowbyteale.content.Challenge;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * One challenge of a run, snapshotted at start in position order (design §9.2 step 4), so an admin adding a
 * challenge later does not change a run in progress. {@code firstAnswerCorrect} is {@code null} until answered.
 */
@Entity
@Table(name = "run_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RunItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "run_id", nullable = false)
    private Run run;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "challenge_id", nullable = false)
    private Challenge challenge;

    @Column(nullable = false)
    private int position;

    @Column(name = "first_answer_correct")
    private Boolean firstAnswerCorrect;

    @Column(name = "practice_done", nullable = false)
    private boolean practiceDone;

    @Column(name = "hint_revealed", nullable = false)
    private boolean hintRevealed;

    @Column(name = "mentor_used", nullable = false)
    private boolean mentorUsed;

    public RunItem(Run run, Challenge challenge, int position) {
        this.run = run;
        this.challenge = challenge;
        this.position = position;
    }

    public boolean isAnswered() {
        return firstAnswerCorrect != null;
    }

    /**
     * Asking the mentor about this challenge forfeits its first-try bonus (design §17.2 step 2, Q2). It is set before
     * the model call, so an answer sent while the reply is being written gets no bonus either.
     *
     * @return whether the mentor had already been used on this item
     */
    public boolean markMentorUsed() {
        boolean before = mentorUsed;
        mentorUsed = true;
        return before;
    }

    /** The model gave no reply, so the player got no help: the bonus is back if the item is still unanswered. */
    public void undoMentorUsed() {
        if (!isAnswered()) {
            mentorUsed = false;
        }
    }

    /** A workplace scenario has no wrong answer; it is recorded as answered "correctly" and left out of the score. */
    public void recordFirstAnswer(boolean correct) {
        this.firstAnswerCorrect = correct;
    }
}
