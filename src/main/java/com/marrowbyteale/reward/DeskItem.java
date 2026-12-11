package com.marrowbyteale.reward;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** A catalog desk item; players own instances of it as {@link OwnedDeskItem}s, which carry the enhancement level. */
@Entity
@Table(name = "desk_items")
@DiscriminatorValue("DESK_ITEM")
@PrimaryKeyJoinColumn(name = "reward_id")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeskItem extends Reward {

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private DeskSlot slot;

    @Column(name = "sprite_key", nullable = false, length = 60)
    private String spriteKey;

    public DeskItem(String code, String name, String description, DeskSlot slot, String spriteKey) {
        super(code, name, description);
        this.slot = slot;
        this.spriteKey = spriteKey;
    }
}
