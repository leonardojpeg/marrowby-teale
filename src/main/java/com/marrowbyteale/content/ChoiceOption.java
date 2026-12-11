package com.marrowbyteale.content;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** An answer option of a multiple choice challenge, or a fix option of a spot-the-bug challenge. */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChoiceOption {

    @Column(nullable = false, length = 300)
    private String text;

    @Column(nullable = false)
    private boolean correct;

    public ChoiceOption(String text, boolean correct) {
        this.text = text;
        this.correct = correct;
    }
}
