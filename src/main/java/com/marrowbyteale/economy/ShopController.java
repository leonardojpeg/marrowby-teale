package com.marrowbyteale.economy;

import com.marrowbyteale.common.PageResponse;
import com.marrowbyteale.economy.dto.PurchaseRequest;
import com.marrowbyteale.economy.dto.PurchaseResponse;
import com.marrowbyteale.economy.dto.PurchaseView;
import com.marrowbyteale.economy.dto.ShopOfferView;
import com.marrowbyteale.security.MarrowbyTealePrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The shop and the caller's purchases: PLAYER only (SecurityConfig). {@code /api/me/**} never takes a user id. */
@RestController
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/api/shop/offers")
    public List<ShopOfferView> offers() {
        return shopService.activeOffers();
    }

    @PostMapping("/api/me/purchases")
    public ResponseEntity<PurchaseResponse> purchase(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @Valid @RequestBody PurchaseRequest request) {
        PurchaseResponse created = shopService.purchase(principal.userId(), request);
        return ResponseEntity.created(URI.create("/api/me/purchases/" + created.id())).body(created);
    }

    @GetMapping("/api/me/purchases")
    public PageResponse<PurchaseView> purchases(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return shopService.history(principal.userId(), page, size);
    }

    @GetMapping("/api/me/purchases/{purchaseId}")
    public PurchaseView purchase(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @PathVariable @Positive long purchaseId) {
        return shopService.findPurchase(principal.userId(), purchaseId);
    }
}
