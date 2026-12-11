package com.marrowbyteale.learning.grading;

import com.marrowbyteale.content.PredictOutputChallenge;
import com.marrowbyteale.learning.grading.Answer.TextAnswer;
import org.springframework.stereotype.Component;

/**
 * Correct when the text equals the expected output exactly, after line endings become {@code \n} and leading and
 * trailing whitespace is removed with {@link String#strip()} (Requirement 6.2). Case and inner spaces count.
 */
@Component
public class PredictOutputGrader implements AnswerGrader<PredictOutputChallenge> {

    @Override
    public Class<PredictOutputChallenge> challengeClass() {
        return PredictOutputChallenge.class;
    }

    @Override
    public boolean isCorrect(PredictOutputChallenge challenge, Answer answer) {
        String text = AnswerGrader.expect(answer, TextAnswer.class).text();
        if (text == null) {
            throw AnswerGrader.mismatch("Type what the program prints.");
        }
        return normalise(text).equals(normalise(challenge.getExpectedOutput()));
    }

    static String normalise(String output) {
        return output.replace("\r\n", "\n").replace('\r', '\n').strip();
    }
}
