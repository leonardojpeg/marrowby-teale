package com.marrowbyteale.account;

import com.marrowbyteale.account.dto.RegistrationRequest;
import com.marrowbyteale.common.GameClock;
import com.marrowbyteale.common.RandomSource;
import com.marrowbyteale.common.config.EconomyProperties;
import com.marrowbyteale.common.error.ConflictException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.PlayerProfileRepository;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Creates a player account and its profile (design §6.3). The role is always PLAYER; nothing in the request sets it. */
@Service
public class RegistrationService {

    private final UserRepository users;
    private final PlayerProfileRepository profiles;
    private final PasswordEncoder passwordEncoder;
    private final RandomSource randomSource;
    private final GameClock clock;
    private final EconomyProperties economy;

    public RegistrationService(UserRepository users, PlayerProfileRepository profiles, PasswordEncoder passwordEncoder,
            RandomSource randomSource, GameClock clock, EconomyProperties economy) {
        this.users = users;
        this.profiles = profiles;
        this.passwordEncoder = passwordEncoder;
        this.randomSource = randomSource;
        this.clock = clock;
        this.economy = economy;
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
        return profiles.save(PlayerProfile.newPlayer(user, subjectKey, request.characterSprite(),
                economy.registrationStoryPoints()));
    }

    private static ConflictException emailTaken() {
        return new ConflictException(ProblemCode.EMAIL_TAKEN, "email", "This email is already registered.");
    }

    private static ConflictException usernameTaken() {
        return new ConflictException(ProblemCode.USERNAME_TAKEN, "username", "This username is taken.");
    }
}
