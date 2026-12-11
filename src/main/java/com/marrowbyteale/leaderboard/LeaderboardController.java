package com.marrowbyteale.leaderboard;

import com.marrowbyteale.leaderboard.dto.AlchemyLeaderboardResponse;
import com.marrowbyteale.security.MarrowbyTealePrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Leaderboards: any logged-in user (SecurityConfig, design §6.5); admins see the board but are never on it. */
@RestController
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping("/api/leaderboards/alchemy")
    public AlchemyLeaderboardResponse alchemy(@AuthenticationPrincipal MarrowbyTealePrincipal principal) {
        return leaderboardService.alchemy(principal.userId());
    }
}
