package com.marrowbyteale.economy;

import com.marrowbyteale.common.GameClock;
import com.marrowbyteale.common.PageResponse;
import com.marrowbyteale.common.error.FieldProblem;
import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.economy.dto.PurchaseRequest;
import com.marrowbyteale.economy.dto.PurchaseResponse;
import com.marrowbyteale.economy.dto.PurchaseView;
import com.marrowbyteale.economy.dto.ShopOfferView;
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.PlayerProfileRepository;
import com.marrowbyteale.player.dto.WalletView;
import com.marrowbyteale.reward.ItemSource;
import com.marrowbyteale.reward.OwnedDeskItem;
import com.marrowbyteale.reward.OwnedDeskItemRepository;
import com.marrowbyteale.reward.dto.InventoryItemView;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The shop of design §11.3. */
@Service
public class ShopService {

    private final ShopOfferRepository offers;
    private final PurchaseRepository purchases;
    private final PlayerProfileRepository profiles;
    private final OwnedDeskItemRepository ownedItems;
    private final WalletService walletService;
    private final GameClock clock;

    public ShopService(ShopOfferRepository offers, PurchaseRepository purchases, PlayerProfileRepository profiles,
            OwnedDeskItemRepository ownedItems, WalletService walletService, GameClock clock) {
        this.offers = offers;
        this.purchases = purchases;
        this.profiles = profiles;
        this.ownedItems = ownedItems;
        this.walletService = walletService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<ShopOfferView> activeOffers() {
        return offers.findByActiveTrueOrderByPositionAscIdAsc().stream().map(ShopOfferView::of).toList();
    }

    /**
     * Locks the player's profile first, so two purchases of one player run one after the other and the second sees
     * the reduced balance; a balance that is too low changes nothing (Requirement 19.5, 19.6).
     */
    @Transactional
    public PurchaseResponse purchase(long playerId, PurchaseRequest request) {
        PlayerProfile profile = profiles.findByIdForUpdate(playerId)
                .orElseThrow(() -> new NotFoundException("No player profile."));
        ShopOffer offer = offers.findById(request.offerId())
                .filter(ShopOffer::isActive)
                .orElseThrow(() -> new NotFoundException("No such offer."));
        int quantity = request.quantity();
        if (offer.getKind() == OfferKind.DESK_ITEM && quantity != 1) {
            throw new MarrowbyTealeException(ProblemCode.VALIDATION_FAILED, "1 field is invalid.",
                    List.of(new FieldProblem("quantity", "A desk item is bought one at a time.")));
        }
        long total = Math.multiplyExact(offer.getPrice(), quantity);
        walletService.debitStoryPoints(profile, total);
        List<InventoryItemView> created = List.of();
        if (offer.getKind() == OfferKind.MATERIAL) {
            walletService.creditMaterial(profile, offer.getMaterial(), Math.multiplyExact(quantity, offer.getQuantity()));
        } else {
            OwnedDeskItem item = ownedItems.save(
                    OwnedDeskItem.plusZero(profile, offer.getDeskItem(), ItemSource.SHOP, clock.now()));
            created = List.of(InventoryItemView.of(item));
        }
        Purchase purchase = purchases.save(new Purchase(profile, offer, quantity, total, clock.now()));
        return new PurchaseResponse(purchase.getId(), offer.getId(), offer.displayName(), quantity, total,
                WalletView.of(profile.getWallet()), created);
    }

    @Transactional(readOnly = true)
    public PageResponse<PurchaseView> history(long playerId, int page, int size) {
        return PageResponse.of(purchases.findByPlayerIdOrderByCreatedAtDescIdDesc(playerId, PageRequest.of(page, size)),
                PurchaseView::of);
    }

    @Transactional(readOnly = true)
    public PurchaseView findPurchase(long playerId, long purchaseId) {
        return purchases.findByIdAndPlayerId(purchaseId, playerId)
                .map(PurchaseView::of)
                .orElseThrow(() -> new NotFoundException("No such purchase."));
    }
}
