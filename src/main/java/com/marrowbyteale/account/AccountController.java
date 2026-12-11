package com.marrowbyteale.account;

import com.marrowbyteale.account.dto.MeResponse;
import com.marrowbyteale.security.MarrowbyTealePrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /** {@code GET /api/me}: any logged-in user; never takes a user id, so it can only ever show the caller. */
    @GetMapping("/api/me")
    public MeResponse me(@AuthenticationPrincipal MarrowbyTealePrincipal principal) {
        return accountService.me(principal.userId());
    }
}
