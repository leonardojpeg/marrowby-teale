package com.marrowbyteale.learning.grading;

import com.marrowbyteale.content.Challenge;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

/**
 * Finds the grader of a challenge's concrete type. Challenges loaded through a lazy association arrive as Hibernate
 * proxies of the abstract parent, so the entity is unproxied before dispatch. Workplace scenarios have no grader:
 * callers check {@link Challenge#isGradable()} first.
 */
@Component
public class GraderRegistry {

    private final Map<Class<?>, AnswerGrader<?>> graders = new HashMap<>();

    public GraderRegistry(List<AnswerGrader<?>> graders) {
        for (AnswerGrader<?> grader : graders) {
            if (this.graders.put(grader.challengeClass(), grader) != null) {
                throw new IllegalStateException("Two graders for " + grader.challengeClass().getSimpleName());
            }
        }
    }

    public boolean isCorrect(Challenge proxyOrEntity, Answer answer) {
        Challenge challenge = (Challenge) Hibernate.unproxy(proxyOrEntity);
        AnswerGrader<?> grader = graders.get(challenge.getClass());
        if (grader == null) {
            throw new IllegalArgumentException(challenge.type() + " challenges are not graded");
        }
        return grade(grader, challenge, answer);
    }

    private static <T extends Challenge> boolean grade(AnswerGrader<T> grader, Challenge challenge, Answer answer) {
        return grader.isCorrect(grader.challengeClass().cast(challenge), answer);
    }
}
