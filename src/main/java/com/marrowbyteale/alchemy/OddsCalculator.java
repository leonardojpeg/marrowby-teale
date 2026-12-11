package com.marrowbyteale.alchemy;

import org.springframework.stereotype.Component;

/**
 * The enhancement chance of design §12.1, in basis points:
 * {@code min(9900, base × (100 + 5 × min(failstacks, 20) + 50 × luckyCommit) / 100)}, in {@code long} arithmetic
 * with truncating division. Each failstack adds 5% of the base (at most 20 stacks), a Lucky Commit adds 50% of the
 * base, and the chance never exceeds 99%.
 */
@Component
public class OddsCalculator {

    public static final int MAX_CHANCE_BASIS_POINTS = 9_900;
    public static final int MAX_COUNTED_FAILSTACKS = 20;

    private final AlchemyProperties table;

    public OddsCalculator(AlchemyProperties table) {
        this.table = table;
    }

    public int chanceBasisPoints(int targetLevel, int failstacks, boolean luckyCommit) {
        if (failstacks < 0) {
            throw new IllegalArgumentException("Failstacks cannot be negative: " + failstacks);
        }
        long base = table.forTarget(targetLevel).baseChanceBasisPoints();
        long percent = 100L + 5L * Math.min(failstacks, MAX_COUNTED_FAILSTACKS) + (luckyCommit ? 50L : 0L);
        return (int) Math.min(MAX_CHANCE_BASIS_POINTS, base * percent / 100);
    }
}
