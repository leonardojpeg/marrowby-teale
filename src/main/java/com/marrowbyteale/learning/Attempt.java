package com.marrowbyteale.learning;

import com.marrowbyteale.content.Challenge;
import com.marrowbyteale.player.PlayerProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * One answer (design §9.5 step 3). The answer is stored in its resolved form, with stored option indexes instead of
 * the positions the player saw, together with the content version it was graded against, so later edits never
 * change what it meant.
 */
@Entity
@Table(name = "attempts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Attempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private PlayerProfile player;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "challenge_id", nullable = false)
    private Challenge challenge;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "run_id")
    private Run run;

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "subject_key", nullable = false, length = 16)
    private byte[] subjectKey;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private AttemptContext context;

    @Column(name = "answer_json", nullable = false, columnDefinition = "TEXT")
    private String answerJson;

    @Column(name = "challenge_content_version", nullable = false)
    private int challengeContentVersion;

    /** {@code null} for a workplace scenario, which is not graded. */
    private Boolean correct;

    @Column(nullable = false)
    private boolean scored;

    @Column(name = "first_try", nullable = false)
    private boolean firstTry;

    @Column(name = "hint_used", nullable = false)
    private boolean hintUsed;

    @Column(name = "xp_awarded", nullable = false)
    private int xpAwarded;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Attempt(Run run, Challenge challenge, AttemptContext context, String answerJson, Boolean correct,
            boolean firstTry, int xpAwarded, Instant now) {
        this.player = run.getPlayer();
        this.challenge = challenge;
        this.run = run;
        this.subjectKey = run.getSubjectKey();
        this.context = context;
        this.answerJson = answerJson;
        this.challengeContentVersion = challenge.getContentVersion();
        this.correct = correct;
        this.scored = true;
        this.firstTry = firstTry;
        this.hintUsed = false;
        this.xpAwarded = xpAwarded;
        this.createdAt = now;
    }

    public byte[] getSubjectKey() {
        return subjectKey.clone();
    }
}
