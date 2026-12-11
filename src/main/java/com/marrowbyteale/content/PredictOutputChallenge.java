package com.marrowbyteale.content;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Type what the program prints. */
@Entity
@DiscriminatorValue("PREDICT_OUTPUT")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PredictOutputChallenge extends Challenge {

    @Column(columnDefinition = "TEXT")
    private String code;

    @Column(name = "expected_output", columnDefinition = "TEXT")
    private String expectedOutput;

    @Override
    public ChallengeType type() {
        return ChallengeType.PREDICT_OUTPUT;
    }

    public void replaceContent(String code, String expectedOutput) {
        this.code = code;
        this.expectedOutput = expectedOutput;
    }
}
