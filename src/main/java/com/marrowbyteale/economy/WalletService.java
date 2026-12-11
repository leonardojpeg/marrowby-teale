package com.marrowbyteale.economy;

import com.marrowbyteale.common.error.ConflictException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.Wallet;
import org.springframework.stereotype.Service;

/**
 * The only code that changes balances (design §4.6). Callers pass a profile they have already locked with
 * {@code findByIdForUpdate}, so a check and its debit cannot interleave with another request of the same player.
 */
@Service
public class WalletService {

    public void debitStoryPoints(PlayerProfile lockedProfile, long amount) {
        Wallet wallet = lockedProfile.getWallet();
        if (wallet.getStoryPoints() < amount) {
            throw new ConflictException(ProblemCode.INSUFFICIENT_STORY_POINTS, null,
                    "This costs " + amount + " Story Points; you have " + wallet.getStoryPoints() + ".");
        }
        wallet.addStoryPoints(-amount);
    }

    public void creditStoryPoints(PlayerProfile lockedProfile, long amount) {
        lockedProfile.getWallet().addStoryPoints(amount);
    }

    /** Spends a material the caller has already checked; the wallet refuses a negative balance all the same. */
    public void debitMaterial(PlayerProfile lockedProfile, Material material, int amount) {
        creditMaterial(lockedProfile, material, Math.negateExact(amount));
    }

    public static int balance(PlayerProfile profile, Material material) {
        Wallet wallet = profile.getWallet();
        return switch (material) {
            case COFFEE_BEAN -> wallet.getCoffeeBeans();
            case LUCKY_COMMIT -> wallet.getLuckyCommits();
            case RUBBER_DUCK -> wallet.getRubberDucks();
        };
    }

    public void creditMaterial(PlayerProfile lockedProfile, Material material, int amount) {
        Wallet wallet = lockedProfile.getWallet();
        switch (material) {
            case COFFEE_BEAN -> wallet.addCoffeeBeans(amount);
            case LUCKY_COMMIT -> wallet.addLuckyCommits(amount);
            case RUBBER_DUCK -> wallet.addRubberDucks(amount);
        }
    }
}
