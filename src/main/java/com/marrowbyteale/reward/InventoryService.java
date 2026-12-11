package com.marrowbyteale.reward;

import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.player.PlayerProfileRepository;
import com.marrowbyteale.player.dto.WalletView;
import com.marrowbyteale.reward.dto.InventoryItemView;
import com.marrowbyteale.reward.dto.InventoryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final PlayerProfileRepository profiles;
    private final OwnedDeskItemRepository ownedItems;

    public InventoryService(PlayerProfileRepository profiles, OwnedDeskItemRepository ownedItems) {
        this.profiles = profiles;
        this.ownedItems = ownedItems;
    }

    /** The caller's balances and the desk items that still exist (destroyed ones are history). */
    @Transactional(readOnly = true)
    public InventoryResponse inventory(long playerId) {
        var profile = profiles.findById(playerId).orElseThrow(() -> new NotFoundException("No player profile."));
        var items = ownedItems.findByOwnerIdAndDestroyedAtIsNullOrderById(playerId).stream()
                .map(InventoryItemView::of)
                .toList();
        return new InventoryResponse(WalletView.of(profile.getWallet()), items);
    }
}
