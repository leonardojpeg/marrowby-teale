package com.marrowbyteale.player;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ReputationTest {

    @Test
    void deltasAddUp() {
        Reputation reputation = Reputation.neutral();
        reputation.apply(2, -1, 0);
        reputation.apply(1, -1, 3);
        assertThat(reputation.getSecurity()).isEqualTo(3);
        assertThat(reputation.getOperations()).isEqualTo(-2);
        assertThat(reputation.getManagement()).isEqualTo(3);
    }

    @Test
    void eachDepartmentStaysWithinMinusAndPlusOneHundred() {
        Reputation reputation = Reputation.neutral();
        for (int i = 0; i < 60; i++) {
            reputation.apply(3, -3, 0);
        }
        reputation.apply(0, 0, Integer.MAX_VALUE);
        assertThat(reputation.getSecurity()).isEqualTo(Reputation.MAX);
        assertThat(reputation.getOperations()).isEqualTo(Reputation.MIN);
        assertThat(reputation.getManagement()).isEqualTo(Reputation.MAX);
        reputation.apply(-1, 1, 0);
        assertThat(reputation.getSecurity()).isEqualTo(99);
        assertThat(reputation.getOperations()).isEqualTo(-99);
    }
}
