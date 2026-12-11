package com.marrowbyteale.learning.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marrowbyteale.learning.RunStatus;
import com.marrowbyteale.player.dto.WalletView;
import java.util.List;

/**
 * The answer response of design §9.6, reduced to what the slice computes (no mastery, streak, daily goal, badges
 * or practice phase). {@code correct} is {@code null} for a workplace scenario; {@code correctAnswer} uses the
 * positions and keys of the view the player saw.
 */
public record AnswerResult(
        Boolean correct,
        String explanation,
        CorrectAnswer correctAnswer,
        Xp xp,
        Level level,
        StoryPoints storyPoints,
        Materials materials,
        ReputationChange reputation,
        RunProgress run) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CorrectAnswer(Integer optionId, String text, Integer lineNumber, Integer fixOptionId,
            List<String> lineKeys) {
    }

    public record Xp(int awarded, int base, boolean firstTryBonus, boolean replayFactorApplied) {
    }

    public record Level(int before, int after, String title, long storyPoints, boolean newTitleBand) {
    }

    public record StoryPoints(long awarded, long balance, List<String> sources) {
    }

    public record Materials(int coffeeBeans, int luckyCommits, int rubberDucks, WalletView wallet) {
    }

    public record ReputationChange(int security, int operations, int management) {
    }

    public record RunProgress(int index, int total, RunStatus status, Integer scorePercent, Boolean passed,
            List<Long> unlockedLessonIds) {
    }
}
