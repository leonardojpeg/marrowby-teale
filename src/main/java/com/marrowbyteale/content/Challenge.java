package com.marrowbyteale.content;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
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
 * Parent of the six challenge types (design §4.3). {@code SINGLE_TABLE}: challenges are nearly always read
 * polymorphically (a lesson's challenges in order), so one table without joins, and every foreign key to "a
 * challenge" points at one table. The cost, nullable subclass columns, is paid by {@code ContentValidator} and the
 * per-type {@code CHECK} constraints of V2. Grading logic lives in services, not here.
 */
@Entity
@Table(name = "challenges")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING, length = 24)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class Challenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id")
    private Lesson lesson;

    private Integer position;

    @Column(nullable = false)
    private int difficulty;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 24)
    private Topic topic;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String prompt;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @Column(length = 500)
    private String hint;

    /** Admin metadata: the content goes beyond the coursework notes (D178); never shown to players. */
    @Column(name = "beyond_notes", nullable = false)
    private boolean beyondNotes;

    @Column(name = "source_ref", length = 120)
    private String sourceRef;

    @Column(nullable = false)
    private boolean archived;

    /** Raised on every save that changes what a player sees or how an answer is graded (design §4.5). */
    @Column(name = "content_version", nullable = false)
    private int contentVersion;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public abstract ChallengeType type();

    /** Whether an answer can be right or wrong; a workplace scenario only has better and worse choices. */
    public boolean isGradable() {
        return true;
    }

    public void updateCommon(Lesson lesson, Integer position, int difficulty, Topic topic, String prompt,
            String explanation, String hint, boolean beyondNotes, String sourceRef, Instant now) {
        this.lesson = lesson;
        this.position = position;
        this.difficulty = difficulty;
        this.topic = topic;
        this.prompt = prompt;
        this.explanation = explanation;
        this.hint = hint;
        this.beyondNotes = beyondNotes;
        this.sourceRef = sourceRef;
        this.updatedAt = now;
    }

    public void bumpContentVersion() {
        contentVersion++;
    }

    /** Takes the challenge out of new runs while keeping it for the attempts and runs that point at it (§19.2). */
    public void archive(Instant now) {
        archived = true;
        position = null;
        updatedAt = now;
    }
}
