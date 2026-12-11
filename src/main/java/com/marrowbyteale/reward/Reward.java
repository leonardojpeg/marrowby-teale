package com.marrowbyteale.reward;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Parent of Badge, Title and DeskItem (design §4.3). {@code JOINED}: the catalog is small, it is mostly read by
 * concrete type, and each ownership table can reference its own subclass table, so the database itself keeps a
 * badge row from pointing at a desk item.
 */
@Entity
@Table(name = "rewards")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING, length = 16)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String code;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(length = 300)
    private String description;

    protected Reward(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }
}
