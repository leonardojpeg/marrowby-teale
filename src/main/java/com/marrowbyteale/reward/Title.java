package com.marrowbyteale.reward;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** A title a player can equip. No columns of its own; its table exists so references can point at titles only. */
@Entity
@Table(name = "titles")
@DiscriminatorValue("TITLE")
@PrimaryKeyJoinColumn(name = "reward_id")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Title extends Reward {

    public Title(String code, String name, String description) {
        super(code, name, description);
    }
}
