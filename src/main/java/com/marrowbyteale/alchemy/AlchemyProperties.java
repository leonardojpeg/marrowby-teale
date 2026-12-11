package com.marrowbyteale.alchemy;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * {@code marrowbyteale.alchemy.levels}: the 15-row table of design §22.2. It is configuration, not admin-editable
 * (D50). Beyond the per-field limits, the table must list +1 to +15 in order, the base chance must never rise and the
 * bean cost never fall from one level to the next, and each row's failure band must be the design's; a table that
 * breaks any of these stops the application from starting.
 */
@Validated
@ConfigurationProperties("marrowbyteale.alchemy")
public record AlchemyProperties(@NotNull @Size(min = 15, max = 15) List<@Valid @NotNull AlchemyLevel> levels) {

    public AlchemyProperties {
        if (levels == null || levels.size() != 15) {
            throw new IllegalArgumentException("marrowbyteale.alchemy.levels must have 15 rows");
        }
        for (int i = 0; i < levels.size(); i++) {
            AlchemyLevel row = levels.get(i);
            if (row.target() != i + 1) {
                throw new IllegalArgumentException("Row " + (i + 1) + " must be target +" + (i + 1));
            }
            if (row.baseChanceBasisPoints() < 1 || row.baseChanceBasisPoints() > 9_900 || row.coffeeBeans() < 1) {
                throw new IllegalArgumentException("Row +" + row.target() + " is out of range");
            }
            if (row.failureBand() != FailureBand.forTarget(row.target())) {
                throw new IllegalArgumentException("Row +" + row.target() + " must fail as "
                        + FailureBand.forTarget(row.target()));
            }
            if (i > 0) {
                AlchemyLevel previous = levels.get(i - 1);
                if (row.baseChanceBasisPoints() > previous.baseChanceBasisPoints()) {
                    throw new IllegalArgumentException("Row +" + row.target() + " has a higher base chance than +"
                            + previous.target());
                }
                if (row.coffeeBeans() < previous.coffeeBeans()) {
                    throw new IllegalArgumentException("Row +" + row.target() + " costs fewer beans than +"
                            + previous.target());
                }
            }
        }
        levels = List.copyOf(levels);
    }

    /** The row for reaching {@code target} (+1 to +15). */
    public AlchemyLevel forTarget(int target) {
        if (target < 1 || target > levels.size()) {
            throw new IllegalArgumentException("Target must be +1 to +15: " + target);
        }
        return levels.get(target - 1);
    }
}
