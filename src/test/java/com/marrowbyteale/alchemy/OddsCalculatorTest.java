package com.marrowbyteale.alchemy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.ClassPathResource;

/** The odds of design §12.1 over the table that {@code application.yml} really ships (§22.2). */
class OddsCalculatorTest {

    private static final AlchemyProperties TABLE = loadTable();

    private final OddsCalculator odds = new OddsCalculator(TABLE);

    private static AlchemyProperties loadTable() {
        try {
            var sources = new YamlPropertySourceLoader().load("application", new ClassPathResource("application.yml"));
            return new Binder(ConfigurationPropertySources.from(sources))
                    .bind("marrowbyteale.alchemy", AlchemyProperties.class)
                    .orElseThrow(() -> new IllegalStateException("marrowbyteale.alchemy is missing"));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @ParameterizedTest(name = "+{0}, {1} failstacks, lucky {2} -> {3}")
    @CsvSource({
            "1, 0, false, 9500",
            "1, 20, false, 9900",
            "3, 0, false, 8500",
            "4, 0, false, 6500",
            "4, 10, false, 9750",
            "9, 0, true, 4200",
            "10, 0, false, 2000",
            "10, 20, false, 4000",
            "10, 25, false, 4000",
            "10, 20, true, 5000",
            "12, 3, false, 1265",
            "13, 1, false, 840",
            "15, 0, false, 300",
            "15, 0, true, 450",
            "15, 20, true, 750"
    })
    void chanceFollowsTheIntegerExpression(int target, int failstacks, boolean lucky, int basisPoints) {
        assertThat(odds.chanceBasisPoints(target, failstacks, lucky)).isEqualTo(basisPoints);
    }

    @Test
    void theChanceNeverExceedsNinetyNinePercent() {
        for (int target = 1; target <= 15; target++) {
            assertThat(odds.chanceBasisPoints(target, 20, true)).isLessThanOrEqualTo(9_900);
        }
        assertThat(odds.chanceBasisPoints(2, 20, true)).isEqualTo(9_900);
    }

    @Test
    void theShippedTableIsTheDesignTable() {
        assertThat(TABLE.levels()).extracting(AlchemyLevel::baseChanceBasisPoints)
                .containsExactly(9500, 9000, 8500, 6500, 5500, 4500, 3800, 3200, 2800, 2000, 1500, 1100, 800, 500, 300);
        assertThat(TABLE.levels()).extracting(AlchemyLevel::coffeeBeans)
                .containsExactly(1, 1, 2, 3, 5, 5, 6, 7, 8, 10, 12, 14, 16, 18, 20);
        assertThat(TABLE.forTarget(3).failureBand()).isEqualTo(FailureBand.KEPT);
        assertThat(TABLE.forTarget(4).failureBand()).isEqualTo(FailureBand.RESET);
        assertThat(TABLE.forTarget(10).failureBand()).isEqualTo(FailureBand.DESTROYED);
    }

    @Test
    void invalidInputsAreRefused() {
        assertThatThrownBy(() -> odds.chanceBasisPoints(0, 0, false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> odds.chanceBasisPoints(16, 0, false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> odds.chanceBasisPoints(1, -1, false)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aBrokenTableStopsTheStart() {
        assertThatThrownBy(() -> new AlchemyProperties(TABLE.levels().subList(0, 14)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AlchemyProperties(replace(4, new AlchemyLevel(5, 6600, 5, FailureBand.RESET))))
                .hasMessageContaining("higher base chance");
        assertThatThrownBy(() -> new AlchemyProperties(replace(4, new AlchemyLevel(5, 5500, 2, FailureBand.RESET))))
                .hasMessageContaining("fewer beans");
        assertThatThrownBy(() -> new AlchemyProperties(replace(9, new AlchemyLevel(10, 2000, 10, FailureBand.RESET))))
                .hasMessageContaining("must fail as DESTROYED");
        assertThatThrownBy(() -> new AlchemyProperties(replace(0, new AlchemyLevel(2, 9500, 1, FailureBand.KEPT))))
                .hasMessageContaining("must be target +1");
    }

    private static List<AlchemyLevel> replace(int index, AlchemyLevel row) {
        List<AlchemyLevel> rows = new ArrayList<>(TABLE.levels());
        rows.set(index, row);
        return rows;
    }
}
