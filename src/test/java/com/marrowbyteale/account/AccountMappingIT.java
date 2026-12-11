package com.marrowbyteale.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.marrowbyteale.player.CharacterSprite;
import com.marrowbyteale.player.OnboardingStep;
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.PlayerProfileRepository;
import com.marrowbyteale.progression.DailyGoal;
import java.time.Instant;
import java.security.SecureRandom;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

/** The context starts with {@code ddl-auto: validate} against the V1 schema, and users and profiles round-trip. */
@SpringBootTest
@ActiveProfiles("test")
class AccountMappingIT {

    @Autowired
    private UserRepository users;

    @Autowired
    private PlayerProfileRepository profiles;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void userAndProfileRoundTrip() {
        String name = "map_" + UUID.randomUUID().toString().substring(0, 8);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        byte[] subjectKey = randomKey();

        Long id = transactionTemplate.execute(status -> {
            User user = users.save(User.registeredPlayer("  " + name.toUpperCase() + "@Example.TEST ", name, "{hash}", now));
            profiles.save(PlayerProfile.newPlayer(user, subjectKey, CharacterSprite.SPRITE_3, 100));
            return user.getId();
        });

        User user = users.findByEmail(name + "@example.test").orElseThrow();
        assertThat(user.getId()).isEqualTo(id);
        assertThat(user.getRole()).isEqualTo(Role.PLAYER);
        assertThat(user.getUsernameKey()).isEqualTo(name);
        assertThat(user.getCreatedAt()).isEqualTo(now);
        assertThat(users.existsByUsernameKey(name)).isTrue();

        PlayerProfile profile = profiles.findById(id).orElseThrow();
        assertThat(profile.getSubjectKey()).isEqualTo(subjectKey);
        assertThat(profile.getSprite()).isEqualTo(CharacterSprite.SPRITE_3);
        assertThat(profile.getLevel()).isEqualTo(1);
        assertThat(profile.getDailyGoal()).isEqualTo(DailyGoal.REGULAR);
        assertThat(profile.getOnboardingStep()).isEqualTo(OnboardingStep.PLACEMENT);
        assertThat(profile.getPlacement()).isNull();
        assertThat(profile.getWallet().getStoryPoints()).isEqualTo(100);
    }

    @Test
    void lockingFinderRunsInATransaction() {
        String name = "lock_" + UUID.randomUUID().toString().substring(0, 8);
        Long id = transactionTemplate.execute(status -> {
            User user = users.save(User.registeredPlayer(name + "@example.test", name, "{hash}", Instant.now()));
            profiles.save(PlayerProfile.newPlayer(user, randomKey(), CharacterSprite.SPRITE_1, 0));
            return user.getId();
        });

        Long locked = transactionTemplate.execute(status -> profiles.findByIdForUpdate(id).orElseThrow().getId());

        assertThat(locked).isEqualTo(id);
    }

    private static byte[] randomKey() {
        byte[] key = new byte[16];
        new SecureRandom().nextBytes(key);
        return key;
    }
}
