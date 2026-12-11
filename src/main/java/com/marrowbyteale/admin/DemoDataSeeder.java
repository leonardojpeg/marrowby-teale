package com.marrowbyteale.admin;

import com.marrowbyteale.account.RegistrationService;
import com.marrowbyteale.account.User;
import com.marrowbyteale.account.UserRepository;
import com.marrowbyteale.account.dto.RegistrationRequest;
import com.marrowbyteale.common.GameClock;
import com.marrowbyteale.common.startup.StartupTask;
import com.marrowbyteale.economy.Material;
import com.marrowbyteale.economy.WalletService;
import com.marrowbyteale.player.CharacterSprite;
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.PlayerProfileRepository;
import com.marrowbyteale.reward.DeskItemRepository;
import com.marrowbyteale.reward.ItemSource;
import com.marrowbyteale.reward.OwnedDeskItem;
import com.marrowbyteale.reward.OwnedDeskItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Local demo accounts (design §21.2), created only in the local profile and only when no user exists: an admin, a
 * freshly registered player and an "alchemist" with materials and enhanced items for the roll demo. The password
 * comes from {@code MARROWBYTEALE_DEMO_PASSWORD} in the git-ignored .env, never from the repository.
 */
@Component
@Order(4)
@Profile("local")
@ConditionalOnBooleanProperty("marrowbyteale.demo.seed")
public class DemoDataSeeder implements StartupTask {

    public static final String ADMIN_EMAIL = "admin@marrowby-teale.local";
    public static final String PLAYER_EMAIL = "player@marrowby-teale.local";
    public static final String ALCHEMIST_EMAIL = "alchemist@marrowby-teale.local";

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final int MIN_PASSWORD_LENGTH = 10;

    private final UserRepository users;
    private final PlayerProfileRepository profiles;
    private final RegistrationService registrationService;
    private final WalletService walletService;
    private final DeskItemRepository deskItems;
    private final OwnedDeskItemRepository ownedItems;
    private final PasswordEncoder passwordEncoder;
    private final GameClock clock;
    private final String password;

    public DemoDataSeeder(UserRepository users, PlayerProfileRepository profiles,
            RegistrationService registrationService, WalletService walletService, DeskItemRepository deskItems,
            OwnedDeskItemRepository ownedItems, PasswordEncoder passwordEncoder, GameClock clock,
            @Value("${marrowbyteale.demo.password:}") String password) {
        this.users = users;
        this.profiles = profiles;
        this.registrationService = registrationService;
        this.walletService = walletService;
        this.deskItems = deskItems;
        this.ownedItems = ownedItems;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.password = password;
    }

    @Override
    public void run() {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException("The demo seed needs MARROWBYTEALE_DEMO_PASSWORD (at least "
                    + MIN_PASSWORD_LENGTH + " characters) in .env, or marrowbyteale.demo.seed=false.");
        }
        if (users.count() > 0) {
            return;
        }
        users.save(User.admin(ADMIN_EMAIL, "demo_admin", passwordEncoder.encode(password), clock.now()));
        registrationService.register(registration("demo_player", PLAYER_EMAIL, CharacterSprite.SPRITE_1));
        PlayerProfile alchemist = registrationService.register(
                registration("demo_alchemist", ALCHEMIST_EMAIL, CharacterSprite.SPRITE_5));
        equipAlchemist(alchemist.getId());
        log.info("Seeded the demo accounts demo_admin, demo_player and demo_alchemist");
    }

    private RegistrationRequest registration(String username, String email, CharacterSprite sprite) {
        return new RegistrationRequest(username, email, password, sprite, true, true);
    }

    /** 2 000 Story Points, 60 Coffee Beans, 3 Lucky Commits, 2 Rubber Ducks, a +6 keyboard and a +9 mug. */
    private void equipAlchemist(long profileId) {
        PlayerProfile profile = profiles.findByIdForUpdate(profileId).orElseThrow();
        walletService.creditStoryPoints(profile, 2_000 - profile.getWallet().getStoryPoints());
        walletService.creditMaterial(profile, Material.COFFEE_BEAN, 60);
        walletService.creditMaterial(profile, Material.LUCKY_COMMIT, 3);
        walletService.creditMaterial(profile, Material.RUBBER_DUCK, 2);
        profile.unlockAlchemy();
        ownedItems.save(OwnedDeskItem.atLevel(profile, deskItems.findByCode("STARTER_KEYBOARD").orElseThrow(), 6,
                ItemSource.ADMIN_GRANT, clock.now()));
        ownedItems.save(OwnedDeskItem.atLevel(profile, deskItems.findByCode("CHIPPED_MUG").orElseThrow(), 9,
                ItemSource.ADMIN_GRANT, clock.now()));
    }
}
