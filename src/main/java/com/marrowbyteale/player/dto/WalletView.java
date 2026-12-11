package com.marrowbyteale.player.dto;

import com.marrowbyteale.player.Wallet;

/** The four balances as the client sees them. */
public record WalletView(long storyPoints, int coffeeBeans, int luckyCommits, int rubberDucks) {

    public static WalletView of(Wallet wallet) {
        return new WalletView(wallet.getStoryPoints(), wallet.getCoffeeBeans(), wallet.getLuckyCommits(),
                wallet.getRubberDucks());
    }
}
