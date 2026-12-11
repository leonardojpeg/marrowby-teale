package com.marrowbyteale.reward.dto;

import com.marrowbyteale.reward.DeskSlot;
import com.marrowbyteale.reward.GlowTier;
import com.marrowbyteale.reward.OwnedDeskItem;

/** One owned desk item: {@code level} is the enhancement level, {@code glowTier} follows from it. */
public record InventoryItemView(long id, String name, DeskSlot slot, int level, GlowTier glowTier, boolean equipped) {

    public static InventoryItemView of(OwnedDeskItem item) {
        return new InventoryItemView(item.getId(), item.getDeskItem().getName(), item.getDeskItem().getSlot(),
                item.getEnhancementLevel(), GlowTier.forLevel(item.getEnhancementLevel()), item.isEquipped());
    }
}
