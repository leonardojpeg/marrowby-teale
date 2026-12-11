package com.marrowbyteale.reward;

import com.marrowbyteale.reward.dto.InventoryResponse;
import com.marrowbyteale.security.MarrowbyTealePrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /** {@code GET /api/me/inventory}: PLAYER only. */
    @GetMapping("/api/me/inventory")
    public InventoryResponse inventory(@AuthenticationPrincipal MarrowbyTealePrincipal principal) {
        return inventoryService.inventory(principal.userId());
    }
}
