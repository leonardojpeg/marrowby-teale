package com.marrowbyteale.economy;

import com.marrowbyteale.common.error.FieldProblem;
import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.economy.dto.ShopOfferAdminView;
import com.marrowbyteale.economy.dto.ShopOfferRequest;
import com.marrowbyteale.reward.DeskItem;
import com.marrowbyteale.reward.DeskItemRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Admin CRUD for shop offers (design §7.4, §11.3). */
@Service
public class ShopOfferAdminService {

    private final ShopOfferRepository offers;
    private final PurchaseRepository purchases;
    private final DeskItemRepository deskItems;

    public ShopOfferAdminService(ShopOfferRepository offers, PurchaseRepository purchases,
            DeskItemRepository deskItems) {
        this.offers = offers;
        this.purchases = purchases;
        this.deskItems = deskItems;
    }

    @Transactional(readOnly = true)
    public List<ShopOfferAdminView> list() {
        return offers.findAllByOrderByPositionAscIdAsc().stream().map(ShopOfferAdminView::of).toList();
    }

    @Transactional(readOnly = true)
    public ShopOfferAdminView get(long id) {
        return ShopOfferAdminView.of(find(id));
    }

    @Transactional
    public ShopOfferAdminView create(ShopOfferRequest request) {
        DeskItem deskItem = deskItemFor(request);
        ShopOffer offer = new ShopOffer(request.material(), deskItem, request.quantity(), request.price(),
                isActive(request), request.position());
        return ShopOfferAdminView.of(offers.save(offer));
    }

    @Transactional
    public ShopOfferAdminView update(long id, ShopOfferRequest request) {
        ShopOffer offer = find(id);
        DeskItem deskItem = deskItemFor(request);
        offer.update(request.material(), deskItem, request.quantity(), request.price(), isActive(request),
                request.position());
        return ShopOfferAdminView.of(offer);
    }

    @Transactional
    public ShopOfferAdminView setActive(long id, boolean active) {
        ShopOffer offer = find(id);
        offer.setActive(active);
        return ShopOfferAdminView.of(offer);
    }

    /** Deletes an offer nobody bought; one with purchases is deactivated so the history keeps pointing at it. */
    @Transactional
    public void delete(long id) {
        ShopOffer offer = find(id);
        if (purchases.existsByOfferId(id)) {
            offer.setActive(false);
        } else {
            offers.delete(offer);
        }
    }

    private ShopOffer find(long id) {
        return offers.findById(id).orElseThrow(() -> new NotFoundException("No such offer."));
    }

    /** Checks the kind against the material / desk item pair and loads the desk item if there is one. */
    private DeskItem deskItemFor(ShopOfferRequest request) {
        if (request.kind() == OfferKind.MATERIAL) {
            if (request.material() == null || request.deskItemId() != null) {
                throw invalid("material", "A MATERIAL offer names a material and no desk item.");
            }
            return null;
        }
        if (request.deskItemId() == null || request.material() != null) {
            throw invalid("deskItemId", "A DESK_ITEM offer names a desk item and no material.");
        }
        if (request.quantity() != 1) {
            throw invalid("quantity", "A desk item offer sells exactly 1 item.");
        }
        return deskItems.findById(request.deskItemId()).orElseThrow(() -> new NotFoundException("No such desk item."));
    }

    private static boolean isActive(ShopOfferRequest request) {
        return request.active() == null || request.active();
    }

    private static MarrowbyTealeException invalid(String field, String message) {
        return new MarrowbyTealeException(ProblemCode.VALIDATION_FAILED, "1 field is invalid.",
                List.of(new FieldProblem(field, message)));
    }
}
