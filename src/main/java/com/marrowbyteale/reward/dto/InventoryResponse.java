package com.marrowbyteale.reward.dto;

import com.marrowbyteale.player.dto.WalletView;
import java.util.List;

/** {@code GET /api/me/inventory}; badges and titles join when they can be earned (Future Work). */
public record InventoryResponse(WalletView wallet, List<InventoryItemView> items) {
}
