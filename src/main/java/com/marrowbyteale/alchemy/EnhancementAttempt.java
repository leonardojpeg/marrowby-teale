package com.marrowbyteale.alchemy;

import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.reward.OwnedDeskItem;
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
 * One enhancement attempt, written in the same transaction that spends the materials and applies the outcome
 * (design §12.2 step 10), so no material is ever spent without a recorded outcome. {@code itemName} is a snapshot:
 * the history keeps it after the item is destroyed.
 */
@Entity
@Table(name = "enhancement_attempts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EnhancementAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private PlayerProfile player;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owned_item_id")
    private OwnedDeskItem item;

    @Column(name = "item_name", nullable = false, length = 60)
    private String itemName;

    @Column(name = "start_level", nullable = false)
    private int startLevel;

    @Column(name = "target_level", nullable = false)
    private int targetLevel;

    @Column(name = "coffee_beans_used", nullable = false)
    private int coffeeBeansUsed;

    @Column(name = "lucky_commit_used", nullable = false)
    private boolean luckyCommitUsed;

    @Column(name = "rubber_duck_used", nullable = false)
    private boolean rubberDuckUsed;

    @Column(name = "failstacks_before", nullable = false)
    private int failstacksBefore;

    @Column(name = "chance_basis_points", nullable = false)
    private int chanceBasisPoints;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private EnhancementOutcome outcome;

    /** Set by the local presenter switch (§12.5), which is Future Work in the slice; always false here. */
    @Column(nullable = false)
    private boolean forced;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public EnhancementAttempt(PlayerProfile player, OwnedDeskItem item, int startLevel, int coffeeBeansUsed,
            boolean luckyCommitUsed, boolean rubberDuckUsed, int failstacksBefore, int chanceBasisPoints,
            EnhancementOutcome outcome, Instant now) {
        this.player = player;
        this.item = item;
        this.itemName = item.getDeskItem().getName();
        this.startLevel = startLevel;
        this.targetLevel = startLevel + 1;
        this.coffeeBeansUsed = coffeeBeansUsed;
        this.luckyCommitUsed = luckyCommitUsed;
        this.rubberDuckUsed = rubberDuckUsed;
        this.failstacksBefore = failstacksBefore;
        this.chanceBasisPoints = chanceBasisPoints;
        this.outcome = outcome;
        this.createdAt = now;
    }
}
