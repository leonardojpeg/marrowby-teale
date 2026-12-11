package com.marrowbyteale.account;

import com.marrowbyteale.account.dto.RegistrationRequest;
import com.marrowbyteale.account.dto.SessionResponse;
import com.marrowbyteale.player.PlayerProfile;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players")
public class RegistrationController {

    private final RegistrationService registrationService;
    private final AccountService accountService;

    public RegistrationController(RegistrationService registrationService, AccountService accountService) {
        this.registrationService = registrationService;
        this.accountService = accountService;
    }

    /** {@code POST /api/players}: public; 201 with a Bearer token and the new public profile's URL. */
    @PostMapping
    public ResponseEntity<SessionResponse> register(@Valid @RequestBody RegistrationRequest request) {
        PlayerProfile profile = registrationService.register(request);
        SessionResponse session = accountService.session(profile.getId());
        return ResponseEntity.created(URI.create("/api/players/" + session.me().username())).body(session);
    }
}
