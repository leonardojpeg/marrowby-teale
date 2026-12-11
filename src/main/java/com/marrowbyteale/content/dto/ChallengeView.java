package com.marrowbyteale.content.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marrowbyteale.content.ChallengeType;
import com.marrowbyteale.content.Topic;
import java.util.List;

/**
 * A challenge as a player sees it (design §9.3): options and lines in this run's shuffled order, where
 * {@code optionId} is the position in the shown list. It never holds a correct flag, an expected output, an accepted
 * answer, the buggy line, an accepted order, the explanation or a stored index. Fields the type does not have are
 * left out of the JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ChallengeView(
        long challengeId,
        int contentVersion,
        ChallengeType type,
        String prompt,
        int difficulty,
        Topic topic,
        boolean hasHint,
        String code,
        String codeTemplate,
        Integer lineCount,
        List<OptionView> options,
        List<OptionView> fixOptions,
        List<LineView> lines) {

    public record OptionView(int optionId, String text) {
    }

    public record LineView(String lineKey, String text) {
    }
}
