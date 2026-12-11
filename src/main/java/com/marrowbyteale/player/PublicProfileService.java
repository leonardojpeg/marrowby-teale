package com.marrowbyteale.player;

import com.marrowbyteale.account.Role;
import com.marrowbyteale.account.User;
import com.marrowbyteale.account.UserRepository;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.common.validation.UsernameValidator;
import com.marrowbyteale.player.dto.PublicProfileResponse;
import com.marrowbyteale.player.dto.PublicProfileResponse.EnhancementRecord;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Public player profiles (design §14.5). Admins, opted-out players, unknown names and names that cannot be
 * usernames all give the same 404, so the route confirms nothing about accounts that are not shown.
 */
@Service
public class PublicProfileService {

    /** Title bands of design §10.2: five levels each. Tier 2's LevelCurve becomes the single source of this rule. */
    private static final List<String> TITLES = List.of("Intern", "Junior Developer", "Developer",
            "Senior Developer", "Tech Lead", "Staff Engineer", "Principal Engineer");

    private final UserRepository users;
    private final PlayerProfileRepository profiles;

    public PublicProfileService(UserRepository users, PlayerProfileRepository profiles) {
        this.users = users;
        this.profiles = profiles;
    }

    @Transactional(readOnly = true)
    public PublicProfileResponse profile(String username) {
        if (username == null || !UsernameValidator.PATTERN.matcher(username).matches()) {
            throw notFound();
        }
        User user = users.findByUsernameKey(User.usernameKey(username))
                .filter(u -> u.getRole() == Role.PLAYER)
                .orElseThrow(PublicProfileService::notFound);
        PlayerProfile profile = profiles.findById(user.getId())
                .filter(p -> !p.isLeaderboardOptOut())
                .orElseThrow(PublicProfileService::notFound);
        EnhancementRecord record = profile.getRecordEnhancementLevel() > 0
                ? new EnhancementRecord(profile.getRecordEnhancementLevel(), profile.getRecordItemName(),
                        profile.getRecordReachedAt())
                : null;
        return new PublicProfileResponse(user.getUsername(), profile.getSprite(), "Lv " + profile.getLevel(),
                titleFor(profile.getLevel()), record);
    }

    static String titleFor(int level) {
        int band = Math.min(TITLES.size() - 1, Math.max(0, (level - 1) / 5));
        return TITLES.get(band);
    }

    private static NotFoundException notFound() {
        return new NotFoundException("No such player.");
    }
}
