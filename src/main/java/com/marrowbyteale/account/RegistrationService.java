package com.marrowbyteale.account;

import com.marrowbyteale.account.dto.RegistrationRequest;
import com.marrowbyteale.common.GameClock;
import com.marrowbyteale.common.RandomSource;
import com.marrowbyteale.common.config.EconomyProperties;
import com.marrowbyteale.common.error.ConflictException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.PlayerProfileRepository;
import com.marrowbyteale.reward.DeskItem;
import com.marrowbyteale.reward.DeskItemRepository;
import com.marrowbyteale.reward.ItemSource;
import com.marrowbyteale.reward.OwnedDeskItem;
import com.marrowbyteale.reward.OwnedDeskItemRepository;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creates a player account and its profile (design §6.3). The role is always PLAYER; nothing in the request sets it. */
@Service
public class RegistrationService {

    /** The keyboard every new player starts with, equipped at +0 (design §10.7, D53). */
    public static final String STARTER_ITEM_CODE = "STARTER_KEYBOARD";

    private final UserRepository users;
    private final PlayerProfileRepository profiles;
    private final PasswordEncoder passwordEncoder;
    private final RandomSource randomSource;
    private final GameClock clock;
    private final EconomyProperties economy;
    private final DeskItemRepository deskItems;
    private final OwnedDeskItemRepository ownedItems;

    public RegistrationService(UserRepository users, PlayerProfileRepository profiles, PasswordEncoder passwordEncoder,
            RandomSource randomSource, GameClock clock, EconomyProperties economy, DeskItemRepository deskItems,
            OwnedDeskItemRepository ownedItems) {
        this.users = users;
        this.profiles = profiles;
        this.passwordEncoder = passwordEncoder;
        this.randomSource = randomSource;
        this.clock = clock;
        this.economy = economy;
        this.deskItems = deskItems;
        this.ownedItems = ownedItems;
    }

    @Transactional
    public PlayerProfile register(RegistrationRequest request) {
        String email = User.normaliseEmail(request.email());
        if (users.existsByEmail(email)) {
            throw emailTaken();
        }
        if (users.existsByUsernameKey(User.usernameKey(request.username()))) {
            throw usernameTaken();
        }
        User user = User.registeredPlayer(email, request.username(), passwordEncoder.encode(request.password()),
                clock.now());
        try {
            users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // A parallel registration took the email or name between the check and the insert.
            String message = String.valueOf(e.getMostSpecificCause().getMessage()).toLowerCase(Locale.ROOT);
            throw message.contains("uq_users_email") ? emailTaken() : usernameTaken();
        }
        byte[] subjectKey = new byte[16];
        randomSource.nextBytes(subjectKey);
        PlayerProfile profile = profiles.save(PlayerProfile.newPlayer(user, subjectKey, request.characterSprite(),
                economy.registrationStoryPoints()));
        DeskItem starter = deskItems.findByCode(STARTER_ITEM_CODE)
                .orElseThrow(() -> new IllegalStateException("The catalog has no " + STARTER_ITEM_CODE + "."));
        OwnedDeskItem keyboard = OwnedDeskItem.plusZero(profile, starter, ItemSource.REGISTRATION, clock.now());
        keyboard.equip();
        ownedItems.save(keyboard);
        return profile;
    }

    private static ConflictException emailTaken() {
        return new ConflictException(ProblemCode.EMAIL_TAKEN, "email", "This email is already registered.");
    }

    private static ConflictException usernameTaken() {
        return new ConflictException(ProblemCode.USERNAME_TAKEN, "username", "This username is taken.");
    }
}
