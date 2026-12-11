package com.marrowbyteale.content;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** A workplace decision: every option earns XP by its tier and moves department reputation (Requirement 6.10). */
@Entity
@DiscriminatorValue("WORKPLACE_SCENARIO")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkplaceScenarioChallenge extends Challenge {

    @ElementCollection
    @CollectionTable(name = "challenge_scenario_options", joinColumns = @JoinColumn(name = "challenge_id"))
    @OrderColumn(name = "position")
    private List<ScenarioOption> options = new ArrayList<>();

    @Override
    public ChallengeType type() {
        return ChallengeType.WORKPLACE_SCENARIO;
    }

    @Override
    public boolean isGradable() {
        return false;
    }

    public void replaceContent(List<ScenarioOption> options) {
        this.options.clear();
        this.options.addAll(options);
    }

    public List<ScenarioOption> getOptions() {
        return List.copyOf(options);
    }
}
