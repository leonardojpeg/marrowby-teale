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

/** One player's state in one lesson (design §4.2 view C); unique per (player, lesson). */
@Entity
@Table(name = "lesson_progress")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LessonProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private PlayerProfile player;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @Column(nullable = false)
    private boolean passed;

    @Column(name = "passed_at")
    private Instant passedAt;

    @Column(name = "passed_by_test_out", nullable = false)
    private boolean passedByTestOut;

    @Column(name = "best_score_percent", nullable = false)
    private int bestScorePercent;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private Mastery mastery;

    @Column(name = "first_proficient_day")
    private LocalDate firstProficientDay;

    public LessonProgress(PlayerProfile player, Lesson lesson) {
        this.player = player;
        this.lesson = lesson;
        this.mastery = Mastery.ATTEMPTED;
    }

    /** Keeps the best score of any finished run; mastery ratings are Future Work in the slice. */
    public void recordScore(int scorePercent) {
        bestScorePercent = Math.max(bestScorePercent, scorePercent);
    }

    public void markPassed(Instant now) {
        if (!passed) {
            passed = true;
            passedAt = now;
        }
    }
}
