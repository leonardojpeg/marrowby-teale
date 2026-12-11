package com.marrowbyteale.learning.grading;

import com.marrowbyteale.content.ChoiceOption;
import com.marrowbyteale.content.MultipleChoiceChallenge;
import com.marrowbyteale.learning.grading.Answer.OptionAnswer;
import java.util.List;
import org.springframework.stereotype.Component;

/** Correct when the chosen option is the one marked correct. */
@Component
public class MultipleChoiceGrader implements AnswerGrader<MultipleChoiceChallenge> {

    @Override
    public Class<MultipleChoiceChallenge> challengeClass() {
        return MultipleChoiceChallenge.class;
    }

    @Override
    public boolean isCorrect(MultipleChoiceChallenge challenge, Answer answer) {
        int index = AnswerGrader.expect(answer, OptionAnswer.class).optionIndex();
        List<ChoiceOption> options = challenge.getOptions();
        if (index < 0 || index >= options.size()) {
            throw AnswerGrader.mismatch("No such option.");
        }
        return options.get(index).isCorrect();
    }
}
