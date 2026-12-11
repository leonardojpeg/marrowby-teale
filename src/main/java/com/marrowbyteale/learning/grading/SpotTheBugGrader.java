package com.marrowbyteale.learning.grading;

import com.marrowbyteale.content.ChoiceOption;
import com.marrowbyteale.content.SpotTheBugChallenge;
import com.marrowbyteale.learning.grading.Answer.BugAnswer;
import java.util.List;
import org.springframework.stereotype.Component;

/** Correct only when both the line and the fix are right (Requirement 6.4, D134). */
@Component
public class SpotTheBugGrader implements AnswerGrader<SpotTheBugChallenge> {

    @Override
    public Class<SpotTheBugChallenge> challengeClass() {
        return SpotTheBugChallenge.class;
    }

    @Override
    public boolean isCorrect(SpotTheBugChallenge challenge, Answer answer) {
        BugAnswer bug = AnswerGrader.expect(answer, BugAnswer.class);
        long lineCount = challenge.getCode().lines().count();
        if (bug.lineNumber() < 1 || bug.lineNumber() > lineCount) {
            throw AnswerGrader.mismatch("No such line.");
        }
        List<ChoiceOption> fixes = challenge.getFixOptions();
        if (bug.fixIndex() < 0 || bug.fixIndex() >= fixes.size()) {
            throw AnswerGrader.mismatch("No such fix.");
        }
        return bug.lineNumber() == challenge.getBuggyLine() && fixes.get(bug.fixIndex()).isCorrect();
    }
}
