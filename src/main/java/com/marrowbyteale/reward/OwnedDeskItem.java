package com.marrowbyteale.reward;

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

/** One desk item a player owns, with its own enhancement level; duplicates of one catalog item are allowed (D54). */
@Entity
@Table(name = "owned_desk_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OwnedDeskItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private PlayerProfile owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "desk_item_id", nullable = false)
    private DeskItem deskItem;

    @Column(name = "enhancement_level", nullable = false)
    private int enhancementLevel;

    @Column(name = "level_reached_at")
    private Instant levelReachedAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "equipped_slot", length = 16)
    private DeskSlot equippedSlot;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private ItemSource source;

    @Column(name = "acquired_at", nullable = false)
    private Instant acquiredAt;

    @Column(name = "destroyed_at")
    private Instant destroyedAt;

    private OwnedDeskItem(PlayerProfile owner, DeskItem deskItem, int enhancementLevel, ItemSource source,
            Instant now) {
        if (enhancementLevel < 0 || enhancementLevel > 15) {
            throw new IllegalArgumentException("Enhancement levels run from 0 to 15.");
        }
        this.owner = owner;
        this.deskItem = deskItem;
        this.enhancementLevel = enhancementLevel;
        this.levelReachedAt = enhancementLevel > 0 ? now : null;
        this.source = source;
        this.acquiredAt = now;
    }

    public static OwnedDeskItem plusZero(PlayerProfile owner, DeskItem deskItem, ItemSource source, Instant now) {
        return new OwnedDeskItem(owner, deskItem, 0, source, now);
    }

    /** An item handed out at a given level (demo data, admin grants). */
    public static OwnedDeskItem atLevel(PlayerProfile owner, DeskItem deskItem, int level, ItemSource source,
            Instant now) {
        return new OwnedDeskItem(owner, deskItem, level, source, now);
    }

    /** Puts the item in its catalog slot; the caller makes sure the slot is free (unique owner + slot). */
    public void equip() {
        equippedSlot = deskItem.getSlot();
    }

    public boolean isEquipped() {
        return equippedSlot != null;
    }

    public boolean isDestroyed() {
        return destroyedAt != null;
    }

    /** A successful enhancement: the new level and when it was reached, the leaderboard's tie-breaker (D72). */
    public void reachLevel(int level, Instant now) {
        if (level != enhancementLevel + 1 || level > 15) {
            throw new IllegalArgumentException("An enhancement raises the level by one, up to +15.");
        }
        enhancementLevel = level;
        levelReachedAt = now;
    }

    /** A failure toward +4 to +9 without a Rubber Duck (design §12.2 step 9). */
    public void resetLevel() {
        enhancementLevel = 0;
        levelReachedAt = null;
    }

    /** A failure toward +10 to +15 without a Rubber Duck: the item is gone and its desk slot is empty (D75). */
    public void destroy(Instant now) {
        destroyedAt = now;
        equippedSlot = null;
    }
}
