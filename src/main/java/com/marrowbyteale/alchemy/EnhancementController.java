package com.marrowbyteale.alchemy;

import com.marrowbyteale.alchemy.dto.EnhancementHistoryEntry;
import com.marrowbyteale.alchemy.dto.EnhancementRequest;
import com.marrowbyteale.alchemy.dto.EnhancementResult;
import com.marrowbyteale.alchemy.dto.QuoteResponse;
import com.marrowbyteale.common.PageResponse;
import com.marrowbyteale.security.MarrowbyTealePrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Alchemy: PLAYER only (SecurityConfig), always on the caller's own items. */
@RestController
public class EnhancementController {

    private final EnhancementService enhancementService;

    public EnhancementController(EnhancementService enhancementService) {
        this.enhancementService = enhancementService;
    }

    @GetMapping("/api/me/enhancement-quote")
    public QuoteResponse quote(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @RequestParam @Positive long ownedItemId,
            @RequestParam(defaultValue = "false") boolean useLuckyCommit,
            @RequestParam(defaultValue = "false") boolean useRubberDuck) {
        return enhancementService.quote(principal.userId(), ownedItemId, useLuckyCommit, useRubberDuck);
    }

    @PostMapping("/api/me/enhancements")
    public ResponseEntity<EnhancementResult> enhance(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @Valid @RequestBody EnhancementRequest request) {
        EnhancementResult result = enhancementService.enhance(principal.userId(), request);
        return ResponseEntity.created(URI.create("/api/me/enhancements/" + result.attemptId())).body(result);
    }

    @GetMapping("/api/me/enhancements")
    public PageResponse<EnhancementHistoryEntry> history(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return enhancementService.history(principal.userId(), page, size);
    }

    @GetMapping("/api/me/enhancements/{attemptId}")
    public EnhancementResult attempt(@AuthenticationPrincipal MarrowbyTealePrincipal principal,
            @PathVariable @Positive long attemptId) {
        return enhancementService.attempt(principal.userId(), attemptId);
    }
}
