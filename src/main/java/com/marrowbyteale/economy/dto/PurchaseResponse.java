package com.marrowbyteale.economy.dto;

import com.marrowbyteale.player.dto.WalletView;
import com.marrowbyteale.reward.dto.InventoryItemView;
import java.util.List;

/** Answer to a purchase: the new balances and the desk items it created (none for materials). */
public record PurchaseResponse(long id, long offerId, String name, int quantity, long totalPrice, WalletView wallet,
        List<InventoryItemView> items) {
}
