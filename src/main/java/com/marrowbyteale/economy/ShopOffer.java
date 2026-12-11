package com.marrowbyteale.economy;

import com.marrowbyteale.reward.DeskItem;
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Something the shop sells for Story Points: a pack of one material, or one {@code +0} desk item. */
@Entity
@Table(name = "shop_offers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShopOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private OfferKind kind;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 16)
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "desk_item_id")
    private DeskItem deskItem;

    /** Units per purchase of one offer: a pack of 1 Coffee Bean, for example. */
    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private long price;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private int position;

    public ShopOffer(Material material, DeskItem deskItem, int quantity, long price, boolean active, int position) {
        update(material, deskItem, quantity, price, active, position);
    }

    /** Exactly one of {@code material} and {@code deskItem} is set; the kind follows from which. */
    public void update(Material material, DeskItem deskItem, int quantity, long price, boolean active, int position) {
        if ((material == null) == (deskItem == null)) {
            throw new IllegalArgumentException("An offer sells either a material or a desk item.");
        }
        this.kind = material != null ? OfferKind.MATERIAL : OfferKind.DESK_ITEM;
        this.material = material;
        this.deskItem = deskItem;
        this.quantity = quantity;
        this.price = price;
        this.active = active;
        this.position = position;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String displayName() {
        return kind == OfferKind.MATERIAL ? material.displayName() : deskItem.getName();
    }
}
