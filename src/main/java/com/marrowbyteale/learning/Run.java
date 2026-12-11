package com.marrowbyteale.learning;

import com.marrowbyteale.content.Lesson;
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
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * One play of a lesson (design §4.2 view C, §9.2). {@code shuffleSeed} orders the answer options for this run only
 * and never leaves the server, so the answer path can rebuild the order the player saw (§9.3).
 */
@Entity
@Table(name = "runs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Run {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private PlayerProfile player;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "subject_key", nullable = false, length = 16)
    private byte[] subjectKey;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private RunMode mode;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private RunStatus status;

    @Column(name = "shuffle_seed", nullable = false)
    private long shuffleSeed;

    @Column(nullable = false)
    private LocalDate day;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "last_activity_at", nullable = false)
    private Instant lastActivityAt;

    @Column(name = "score_percent")
    private Integer scorePercent;

    private Boolean passed;

    public Run(PlayerProfile player, Lesson lesson, RunMode mode, long shuffleSeed, LocalDate day, Instant now) {
        this.player = player;
        this.lesson = lesson;
        this.subjectKey = player.getSubjectKey();
        this.mode = mode;
        this.status = RunStatus.IN_PROGRESS;
        this.shuffleSeed = shuffleSeed;
        this.day = day;
        this.startedAt = now;
        this.lastActivityAt = now;
    }

    public byte[] getSubjectKey() {
        return subjectKey.clone();
    }

    public boolean isOpen() {
        return status == RunStatus.IN_PROGRESS;
    }

    public void touch(Instant now) {
        lastActivityAt = now;
    }

    public void complete(int scorePercent, boolean passed) {
        this.status = RunStatus.COMPLETED;
        this.scorePercent = scorePercent;
        this.passed = passed;
    }
}
