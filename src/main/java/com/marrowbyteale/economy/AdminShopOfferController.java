package com.marrowbyteale.economy;

import com.marrowbyteale.economy.dto.ShopOfferActivationRequest;
import com.marrowbyteale.economy.dto.ShopOfferAdminView;
import com.marrowbyteale.economy.dto.ShopOfferRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** {@code /api/admin/shop-offers}: ADMIN only (SecurityConfig). */
@RestController
@RequestMapping("/api/admin/shop-offers")
public class AdminShopOfferController {

    private final ShopOfferAdminService service;

    public AdminShopOfferController(ShopOfferAdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<ShopOfferAdminView> list() {
        return service.list();
    }

    @PostMapping
    public ResponseEntity<ShopOfferAdminView> create(@Valid @RequestBody ShopOfferRequest request) {
        ShopOfferAdminView created = service.create(request);
        return ResponseEntity.created(URI.create("/api/admin/shop-offers/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public ShopOfferAdminView get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public ShopOfferAdminView update(@PathVariable @Positive long id, @Valid @RequestBody ShopOfferRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}")
    public ShopOfferAdminView setActive(@PathVariable @Positive long id,
            @Valid @RequestBody ShopOfferActivationRequest request) {
        return service.setActive(id, request.active());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable @Positive long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
