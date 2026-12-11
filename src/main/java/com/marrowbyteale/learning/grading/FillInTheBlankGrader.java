package com.marrowbyteale.learning.grading;

import com.marrowbyteale.content.FillInTheBlankChallenge;
import com.marrowbyteale.learning.grading.Answer.TextAnswer;
import org.springframework.stereotype.Component;

/** Correct when the stripped text equals one of the accepted answers, case-sensitively (Requirement 6.3). */
@Component
public class FillInTheBlankGrader implements AnswerGrader<FillInTheBlankChallenge> {

    @Override
    public Class<FillInTheBlankChallenge> challengeClass() {
        return FillInTheBlankChallenge.class;
    }

    @Override
    public boolean isCorrect(FillInTheBlankChallenge challenge, Answer answer) {
        String text = AnswerGrader.expect(answer, TextAnswer.class).text();
        if (text == null) {
            throw AnswerGrader.mismatch("Type what goes in the blank.");
        }
        return challenge.getAcceptedAnswers().contains(text.strip());
    }
}
