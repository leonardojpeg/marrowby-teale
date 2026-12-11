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

/** Point at the buggy line, then pick the fix. {@code buggyLine} is 1-based. */
@Entity
@DiscriminatorValue("SPOT_THE_BUG")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SpotTheBugChallenge extends Challenge {

    @Column(columnDefinition = "TEXT")
    private String code;

    @Column(name = "buggy_line")
    private Integer buggyLine;

    @ElementCollection
    @CollectionTable(name = "challenge_fix_options", joinColumns = @JoinColumn(name = "challenge_id"))
    @OrderColumn(name = "position")
    private List<ChoiceOption> fixOptions = new ArrayList<>();

    @Override
    public ChallengeType type() {
        return ChallengeType.SPOT_THE_BUG;
    }

    public void replaceContent(String code, int buggyLine, List<ChoiceOption> fixOptions) {
        this.code = code;
        this.buggyLine = buggyLine;
        this.fixOptions.clear();
        this.fixOptions.addAll(fixOptions);
    }

    public List<ChoiceOption> getFixOptions() {
        return List.copyOf(fixOptions);
    }
}
