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

    public void creditMaterial(PlayerProfile lockedProfile, Material material, int amount) {
        Wallet wallet = lockedProfile.getWallet();
        switch (material) {
            case COFFEE_BEAN -> wallet.addCoffeeBeans(amount);
            case LUCKY_COMMIT -> wallet.addLuckyCommits(amount);
            case RUBBER_DUCK -> wallet.addRubberDucks(amount);
        }
    }
}
