package com.marrowbyteale.content.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marrowbyteale.content.ChallengeType;
import com.marrowbyteale.content.ScenarioTier;
import com.marrowbyteale.content.Topic;
import java.time.Instant;
import java.util.List;

/**
 * A challenge with its answer key, for admins only; players get a different view without it (design §9.3).
 * Fields that the concrete type does not have are left out of the JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ChallengeAdminView(
        long id,
        ChallengeType type,
        Long lessonId,
        Integer position,
        int difficulty,
        Topic topic,
        String prompt,
        String explanation,
        String hint,
        boolean beyondNotes,
        String sourceRef,
        boolean archived,
        int contentVersion,
        Instant updatedAt,
        String code,
        String expectedOutput,
        Integer buggyLine,
        String codeTemplate,
        List<OptionView> options,
        List<OptionView> fixOptions,
        List<String> acceptedAnswers,
        List<LineView> lines,
        List<String> acceptedOrders,
        List<ScenarioOptionView> scenarioOptions) {

    public record OptionView(String text, boolean correct) {
    }

    public record LineView(String key, String text) {
    }

    public record ScenarioOptionView(String text, ScenarioTier tier, int securityDelta, int operationsDelta,
            int managementDelta) {
    }
}
