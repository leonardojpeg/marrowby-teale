package com.marrowbyteale.content;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Put shuffled lines back in order. {@code lines} are in the canonical order; each accepted order is another valid
 * order written as comma-separated 0-based indexes into {@code lines}, such as {@code 2,0,1,3} (design §7.3).
 */
@Entity
@DiscriminatorValue("ORDER_LINES")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderLinesChallenge extends Challenge {

    @ElementCollection
    @CollectionTable(name = "challenge_lines", joinColumns = @JoinColumn(name = "challenge_id"))
    @OrderColumn(name = "position")
    private List<CodeLine> lines = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "challenge_accepted_orders", joinColumns = @JoinColumn(name = "challenge_id"))
    @OrderColumn(name = "position")
    @Column(name = "accepted_order", nullable = false, length = 34)
    private List<String> acceptedOrders = new ArrayList<>();

    @Override
    public ChallengeType type() {
        return ChallengeType.ORDER_LINES;
    }

    public void replaceContent(List<CodeLine> lines, List<String> acceptedOrders) {
        this.lines.clear();
        this.lines.addAll(lines);
        this.acceptedOrders.clear();
        this.acceptedOrders.addAll(acceptedOrders);
    }

    public List<CodeLine> getLines() {
        return List.copyOf(lines);
    }

    public List<String> getAcceptedOrders() {
        return List.copyOf(acceptedOrders);
    }
}
