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

/** Pick the one correct option, optionally about a code snippet. */
@Entity
@DiscriminatorValue("MULTIPLE_CHOICE")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MultipleChoiceChallenge extends Challenge {

    @Column(columnDefinition = "TEXT")
    private String code;

    @ElementCollection
    @CollectionTable(name = "challenge_options", joinColumns = @JoinColumn(name = "challenge_id"))
    @OrderColumn(name = "position")
    private List<ChoiceOption> options = new ArrayList<>();

    @Override
    public ChallengeType type() {
        return ChallengeType.MULTIPLE_CHOICE;
    }

    public void replaceContent(String code, List<ChoiceOption> options) {
        this.code = code;
        this.options.clear();
        this.options.addAll(options);
    }

    public List<ChoiceOption> getOptions() {
        return List.copyOf(options);
    }
}
