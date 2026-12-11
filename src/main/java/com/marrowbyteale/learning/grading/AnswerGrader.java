package com.marrowbyteale.learning.grading;

import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.Challenge;

/**
 * Grades one gradable challenge type by comparison (design §9.4); no grader compiles or runs code. Graders are pure:
 * they read the challenge and the answer and return whether it is correct, so table-driven tests cover them.
 * An answer of the wrong kind, or one that points outside the challenge, is a 400 {@code ANSWER_SHAPE_MISMATCH}.
 */
public interface AnswerGrader<T extends Challenge> {

    Class<T> challengeClass();

    boolean isCorrect(T challenge, Answer answer);

    static <A extends Answer> A expect(Answer answer, Class<A> kind) {
        if (!kind.isInstance(answer)) {
            throw mismatch("This challenge expects a " + kind.getSimpleName() + ".");
        }
        return kind.cast(answer);
    }

    static MarrowbyTealeException mismatch(String detail) {
        return new MarrowbyTealeException(ProblemCode.ANSWER_SHAPE_MISMATCH, detail);
    }
}
