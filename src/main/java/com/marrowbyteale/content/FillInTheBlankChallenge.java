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

/** Complete the one {@code {{blank}}} in the template; any accepted answer counts. */
@Entity
@DiscriminatorValue("FILL_IN_THE_BLANK")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FillInTheBlankChallenge extends Challenge {

    public static final String BLANK = "{{blank}}";

    @Column(name = "code_template", columnDefinition = "TEXT")
    private String codeTemplate;

    @ElementCollection
    @CollectionTable(name = "challenge_accepted_answers", joinColumns = @JoinColumn(name = "challenge_id"))
    @OrderColumn(name = "position")
    @Column(name = "answer", nullable = false, length = 200)
    private List<String> acceptedAnswers = new ArrayList<>();

    @Override
    public ChallengeType type() {
        return ChallengeType.FILL_IN_THE_BLANK;
    }

    public void replaceContent(String codeTemplate, List<String> acceptedAnswers) {
        this.codeTemplate = codeTemplate;
        this.acceptedAnswers.clear();
        this.acceptedAnswers.addAll(acceptedAnswers);
    }

    public List<String> getAcceptedAnswers() {
        return List.copyOf(acceptedAnswers);
    }
}
