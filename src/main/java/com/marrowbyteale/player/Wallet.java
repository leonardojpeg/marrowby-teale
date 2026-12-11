package com.marrowbyteale.player;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Story Points and the three alchemy materials, embedded in the player's profile row so that one row lock guards
 * every balance (design §4.6). Callers check the balance first ({@code WalletService}); the setters here only
 * refuse a negative result as a last line of defence, like the {@code CHECK} constraints.
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Wallet {

    @Column(name = "story_points", nullable = false)
    private long storyPoints;

    @Column(name = "coffee_beans", nullable = false)
    private int coffeeBeans;

    @Column(name = "lucky_commits", nullable = false)
    private int luckyCommits;

    @Column(name = "rubber_ducks", nullable = false)
    private int rubberDucks;

    static Wallet withStoryPoints(long storyPoints) {
        Wallet wallet = new Wallet();
        wallet.storyPoints = storyPoints;
        return wallet;
    }

    public void addStoryPoints(long delta) {
        storyPoints = nonNegative(Math.addExact(storyPoints, delta));
    }

    public void addCoffeeBeans(int delta) {
        coffeeBeans = (int) nonNegative(Math.addExact(coffeeBeans, delta));
    }

    public void addLuckyCommits(int delta) {
        luckyCommits = (int) nonNegative(Math.addExact(luckyCommits, delta));
    }

    public void addRubberDucks(int delta) {
        rubberDucks = (int) nonNegative(Math.addExact(rubberDucks, delta));
    }

    private static long nonNegative(long value) {
        if (value < 0) {
            throw new IllegalStateException("A balance would become negative.");
        }
        return value;
    }
}
