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

/** A badge (Requirement 10); granting badges arrives with milestones and the weekly board. */
@Entity
@Table(name = "badges")
@DiscriminatorValue("BADGE")
@PrimaryKeyJoinColumn(name = "reward_id")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Badge extends Reward {

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private BadgeRarity rarity;

    @Column(name = "icon_key", nullable = false, length = 60)
    private String iconKey;
}
