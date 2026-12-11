package com.marrowbyteale.account;

import com.marrowbyteale.account.dto.MeResponse;
import com.marrowbyteale.account.dto.SessionResponse;
import com.marrowbyteale.common.error.NotFoundException;
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.PlayerProfileRepository;
import com.marrowbyteale.player.dto.WalletView;
import com.marrowbyteale.security.AccessTokenService;
import com.marrowbyteale.security.AccessTokenService.AccessToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reads the caller's own account and wraps it with a fresh access token after registration or login. */
@Service
public class AccountService {

    private final UserRepository users;
    private final PlayerProfileRepository profiles;
    private final AccessTokenService accessTokens;

    public AccountService(UserRepository users, PlayerProfileRepository profiles, AccessTokenService accessTokens) {
        this.users = users;
        this.profiles = profiles;
        this.accessTokens = accessTokens;
    }

    @Transactional(readOnly = true)
    public MeResponse me(long userId) {
        User user = users.findById(userId).orElseThrow(() -> new NotFoundException("No such account."));
        MeResponse.PlayerBlock player = profiles.findById(userId).map(AccountService::playerBlock).orElse(null);
        return new MeResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole(),
                user.isMustChangePassword(), player);
    }

    @Transactional(readOnly = true)
    public SessionResponse session(long userId) {
        MeResponse me = me(userId);
        AccessToken token = accessTokens.issue(userId);
        return SessionResponse.bearer(token.value(), token.expiresAt(), me);
    }

    private static MeResponse.PlayerBlock playerBlock(PlayerProfile profile) {
        return new MeResponse.PlayerBlock(profile.getSprite(), profile.getLevel(), profile.getTotalXp(),
                profile.getDailyGoal(), profile.getPlacement(), profile.getOnboardingStep(),
                profile.isAlchemyUnlocked(), WalletView.of(profile.getWallet()));
    }
}
