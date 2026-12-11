package com.marrowbyteale.player;

import com.marrowbyteale.player.dto.PublicProfileResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicProfileController {

    private final PublicProfileService publicProfileService;

    public PublicProfileController(PublicProfileService publicProfileService) {
        this.publicProfileService = publicProfileService;
    }

    /** {@code GET /api/players/{username}}: public. */
    @GetMapping("/api/players/{username}")
    public PublicProfileResponse profile(@PathVariable String username) {
        return publicProfileService.profile(username);
    }
}
