package com.marrowbyteale.player;

import com.marrowbyteale.account.User;
import com.marrowbyteale.progression.DailyGoal;
import com.marrowbyteale.reward.Title;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A player's game state (design §4.2 view A). Shares the user's primary key ({@code @MapsId}), so a profile cannot
 * exist without its user and authentication code never loads game state.
 */
@Entity
@Table(name = "player_profiles")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlayerProfile {

    @Id
    @Column(name = "user_id")
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    /** 16 random bytes that stand for the player in metrics; never sent to a client (design §18.2). */
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "subject_key", nullable = false, length = 16)
    private byte[] subjectKey;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private CharacterSprite sprite;

    @Column(name = "total_xp", nullable = false)
    private long totalXp;

    @Column(nullable = false)
    private int level;

    @Column(name = "current_streak", nullable = false)
    private int currentStreak;

    @Column(name = "longest_streak", nullable = false)
    private int longestStreak;

    @Column(name = "last_active_day")
    private LocalDate lastActiveDay;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "daily_goal", nullable = false, length = 16)
    private DailyGoal dailyGoal;

    @Column(nullable = false)
    private int failstacks;

    @Column(name = "leaderboard_opt_out", nullable = false)
    private boolean leaderboardOptOut;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 16)
    private Placement placement;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "onboarding_step", nullable = false, length = 24)
    private OnboardingStep onboardingStep;

    @Column(name = "alchemy_unlocked", nullable = false)
    private boolean alchemyUnlocked;

    @Column(name = "alchemy_tutorial_done", nullable = false)
    private boolean alchemyTutorialDone;

    @Column(name = "record_enhancement_level", nullable = false)
    private int recordEnhancementLevel;

    @Column(name = "record_item_name", length = 60)
    private String recordItemName;

    @Column(name = "record_reached_at")
    private Instant recordReachedAt;

    @Embedded
    private Wallet wallet;

    @Embedded
    private Reputation reputation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipped_title_id")
    private Title equippedTitle;

    private PlayerProfile(User user, byte[] subjectKey, CharacterSprite sprite, long startingStoryPoints) {
        this.user = user;
        this.subjectKey = subjectKey.clone();
        this.sprite = sprite;
        this.level = 1;
        this.dailyGoal = DailyGoal.REGULAR;
        this.onboardingStep = OnboardingStep.PLACEMENT;
        this.wallet = Wallet.withStoryPoints(startingStoryPoints);
        this.reputation = Reputation.neutral();
    }

    /** The state right after registration (design §6.3): level 1, no placement yet, the starting Story Points. */
    public static PlayerProfile newPlayer(User user, byte[] subjectKey, CharacterSprite sprite,
            long startingStoryPoints) {
        if (subjectKey.length != 16) {
            throw new IllegalArgumentException("subjectKey must be 16 bytes");
        }
        return new PlayerProfile(user, subjectKey, sprite, startingStoryPoints);
    }

    public byte[] getSubjectKey() {
        return subjectKey.clone();
    }

    public void unlockAlchemy() {
        alchemyUnlocked = true;
    }

    /** Adds XP and moves the level to {@code newLevel}, which the caller computes from the level curve. */
    public void gainXp(int xp, int newLevel) {
        if (xp < 0 || newLevel < level) {
            throw new IllegalArgumentException("XP and levels only go up.");
        }
        totalXp = Math.addExact(totalXp, xp);
        level = newLevel;
    }

    /** Every failure adds one failstack, a destruction and a duck save included (design §12.2 step 9). */
    public void addFailstack() {
        failstacks++;
    }

    public void resetFailstacks() {
        failstacks = 0;
    }

    /** The all-time record shown on the public profile, kept even after the item is destroyed (§12.4). */
    public void recordEnhancement(int enhancementLevel, String itemName, Instant now) {
        if (enhancementLevel > recordEnhancementLevel) {
            recordEnhancementLevel = enhancementLevel;
            recordItemName = itemName;
            recordReachedAt = now;
        }
    }
}
